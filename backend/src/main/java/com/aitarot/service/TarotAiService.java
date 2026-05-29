package com.aitarot.service;

import com.aitarot.model.ChatMessage;
import com.aitarot.model.DivinationSession;
import com.aitarot.model.SpreadPositionMeanings;
import com.aitarot.model.TarotCard;
import com.aitarot.model.dto.TarotReadingRequest;
import com.aitarot.prompt.PromptTemplates;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TarotAiService {

    private final ChatClient chatClient;
    private final SessionService sessionService;

    public Flux<String> chat(String sessionId, String userMessage) {
        DivinationSession session = getSessionOrThrow(sessionId);
        session.getConversationHistory().add(new ChatMessage("user", userMessage));

        String theme = session.getSelectedSpread() != null ? session.getSelectedSpread().getName() : "general";
        return aiCall(PromptTemplates.QUESTION_GUIDANCE
                .replace("{theme}", theme)
                .replace("{userMessage}", userMessage))
                .doOnComplete(() -> saveResponse(session));
    }

    public Flux<String> interpretTarot(String sessionId) {
        DivinationSession session = getSessionOrThrow(sessionId);
        return aiCall(buildPrompt(session))
                .doOnComplete(() -> saveResponse(session));
    }

    public Flux<String> doTarotReading(String sessionId, String question,
                                        TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        Flux<String> result = aiCall(buildPrompt(question, spread, cards));
        return result.doOnComplete(() -> {
            DivinationSession session = sessionService.getSession(sessionId);
            if (session != null) saveResponse(session);
        });
    }

    private Flux<String> aiCall(String prompt) {
        try {
            return chatClient.prompt()
                    .system(PromptTemplates.SYSTEM_ROLE)
                    .user(prompt)
                    .stream()
                    .content()
                    .onErrorResume(e -> {
                        System.err.println("AI调用失败: " + e.getMessage());
                        return Flux.just("\n\n(连接AI服务时出现问题，请稍后重试)");
                    });
        } catch (Exception e) {
            System.err.println("AI异常: " + e.getMessage());
            return Flux.just("\n\n(AI服务暂时不可用)");
        }
    }

    private String buildPrompt(DivinationSession session) {
        return buildPrompt(session.getUserQuestion(), session.getSelectedSpread(), session.getSelectedCards());
    }

    private String buildPrompt(String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        StringBuilder info = new StringBuilder();
        String spreadId = spread != null ? spread.getId() : "unknown";
        String spreadName = spread != null ? spread.getName() : "未知牌阵";

        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            info.append(SpreadPositionMeanings.getPositionMeaning(spreadId, i)).append("：")
               .append(card.getNameCn()).append(" (").append(card.getName()).append(") ")
               .append(card.isUpright() ? "【正位】" : "【逆位】").append("\n");
        }

        return PromptTemplates.TAROT_READING
                .replace("{question}", question)
                .replace("{spreadName}", spreadName)
                .replace("{cardsInfo}", info.toString());
    }

    private DivinationSession getSessionOrThrow(String sessionId) {
        DivinationSession session = sessionService.getSession(sessionId);
        if (session == null) throw new IllegalArgumentException("Session not found: " + sessionId);
        return session;
    }

    private void saveResponse(DivinationSession session) {
        // AI响应完成后会在Controller中保存
    }
}

package com.aitarot.service;

import com.aitarot.config.TarotAiProperties;
import com.aitarot.model.ChatMessage;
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
    private final LocalCliService localCliService;
    private final TarotAiProperties properties;

    public Flux<String> chat(String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards,
                             List<ChatMessage> history, String userMessage) {
        return aiCall(PromptTemplates.FOLLOW_UP
                .replace("{question}", question)
                .replace("{spreadName}", getSpreadName(spread))
                .replace("{spreadGuide}", PromptTemplates.getSpreadGuide(getSpreadId(spread)))
                .replace("{cardsInfo}", buildCardsInfo(spread, cards))
                .replace("{history}", buildHistory(history))
                .replace("{userMessage}", userMessage));
    }

    public Flux<String> doTarotReading(String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        return aiCall(buildPrompt(question, spread, cards));
    }

    private Flux<String> aiCall(String prompt) {
        try {
            return ask(prompt)
                    .onErrorResume(e -> {
                        System.err.println("AI调用失败: " + e.getMessage());
                        return Flux.just("\n\n(连接AI服务时出现问题，请稍后重试)");
                    });
        } catch (Exception e) {
            System.err.println("AI异常: " + e.getMessage());
            return Flux.just("\n\n(AI服务暂时不可用)");
        }
    }

    private Flux<String> ask(String prompt) {
        if (properties.provider() != TarotAiProperties.Provider.DEEPSEEK) {
            return localCliService.ask(PromptTemplates.SYSTEM_ROLE, prompt);
        }
        return chatClient.prompt()
                .system(PromptTemplates.SYSTEM_ROLE)
                .user(prompt)
                .stream()
                .content();
    }

    private String buildPrompt(String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        return PromptTemplates.TAROT_READING
                .replace("{question}", question)
                .replace("{spreadName}", getSpreadName(spread))
                .replace("{spreadGuide}", PromptTemplates.getSpreadGuide(getSpreadId(spread)))
                .replace("{cardsInfo}", buildCardsInfo(spread, cards));
    }

    private String getSpreadName(TarotReadingRequest.SpreadInfo spread) {
        return spread != null ? spread.getName() : "未知牌阵";
    }

    private String getSpreadId(TarotReadingRequest.SpreadInfo spread) {
        return spread != null && spread.getId() != null ? spread.getId() : "unknown";
    }

    private String buildCardsInfo(TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        StringBuilder info = new StringBuilder();
        String spreadId = getSpreadId(spread);

        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            info.append(SpreadPositionMeanings.getPositionMeaning(spreadId, i)).append("：")
               .append(card.getNameCn())
               .append(card.isUpright() ? "（正位）" : "（逆位）").append("\n");
        }
        return info.toString();
    }

    private String buildHistory(List<ChatMessage> history) {
        StringBuilder info = new StringBuilder();
        for (ChatMessage msg : history) {
            info.append("user".equals(msg.getRole()) ? "用户：" : "Flora：")
               .append(msg.getContent()).append("\n");
        }
        return info.toString();
    }
}

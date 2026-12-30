package com.aitarot.service;

import com.aitarot.config.TarotAiProperties;
import com.aitarot.model.ChatMessage;
import com.aitarot.model.SpreadPositionMeanings;
import com.aitarot.model.TarotCard;
import com.aitarot.model.dto.ChatRequest;
import com.aitarot.model.dto.TarotReadingRequest;
import com.aitarot.prompt.PromptTemplates;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TarotAiService {

    private final ChatClient chatClient;
    private final LocalCliService localCliService;
    private final TarotAiProperties properties;

    public Flux<String> chat(ChatRequest request) {
        return aiCall(fillReading(PromptTemplates.FOLLOW_UP, request)
                .replace("{history}", buildHistory(request.getHistory()))
                .replace("{userMessage}", request.getMessage()));
    }

    public Flux<String> doTarotReading(TarotReadingRequest request) {
        return aiCall(fillReading(PromptTemplates.TAROT_READING, request)
                .replace("{sections}", PromptTemplates.getSections(request.getSpread().getId())));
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
        log.info("调用 AI：{}", properties.provider());
        if (properties.provider() != TarotAiProperties.Provider.DEEPSEEK) {
            return localCliService.ask(PromptTemplates.SYSTEM_ROLE, prompt);
        }
        return chatClient.prompt()
                .system(PromptTemplates.SYSTEM_ROLE)
                .user(prompt)
                .stream()
                .content();
    }

    private String fillReading(String template, TarotReadingRequest request) {
        String spreadId = request.getSpread().getId();
        return template
                .replace("{question}", buildQuestion(request))
                .replace("{spreadName}", SpreadPositionMeanings.getSpreadName(spreadId))
                .replace("{spreadGuide}", PromptTemplates.getSpreadGuide(spreadId))
                .replace("{cardsInfo}", buildCardsInfo(spreadId, request.getCards()));
    }

    private String buildQuestion(TarotReadingRequest request) {
        if (!SpreadPositionMeanings.TWO_CHOICE.equals(request.getSpread().getId())) {
            return request.getQuestion();
        }
        return request.getQuestion() + "\n选择 A：" + request.getOptionA() + "\n选择 B：" + request.getOptionB();
    }

    private String buildCardsInfo(String spreadId, List<TarotCard> cards) {
        StringBuilder info = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            info.append(SpreadPositionMeanings.getPositionMeaning(spreadId, i)).append("：")
               .append(card.getNameCn())
               .append(card.getUpright() ? "（正位）" : "（逆位）").append("\n");
        }
        return info.toString();
    }

    private String buildHistory(List<ChatMessage> history) {
        if (history == null) {
            return "";
        }
        StringBuilder info = new StringBuilder();
        for (ChatMessage msg : history) {
            info.append("user".equals(msg.getRole()) ? "用户：" : "Flora：")
               .append(msg.getContent()).append("\n");
        }
        return info.toString();
    }
}

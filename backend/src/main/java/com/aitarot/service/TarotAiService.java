package com.aitarot.service;

import com.aitarot.model.ChatMessage;
import com.aitarot.model.DivinationSession;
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
        DivinationSession session = sessionService.getSession(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }

        session.getConversationHistory().add(new ChatMessage("user", userMessage));

        String prompt = buildGuidancePrompt(session, userMessage);

        Flux<String> responseFlux = chatClient.prompt()
                .system(PromptTemplates.SYSTEM_ROLE)
                .user(prompt)
                .stream()
                .content();

        return responseFlux.doOnComplete(() -> {
            StringBuilder fullResponse = new StringBuilder();
            responseFlux.subscribe(fullResponse::append);
            session.getConversationHistory().add(new ChatMessage("assistant", fullResponse.toString()));
            sessionService.saveSession(session);
        });
    }

    public Flux<String> interpretTarot(String sessionId) {
        DivinationSession session = sessionService.getSession(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }

        String prompt = buildInterpretationPrompt(session);

        return chatClient.prompt()
                .system(PromptTemplates.SYSTEM_ROLE)
                .user(prompt)
                .stream()
                .content();
    }

    public Flux<String> doTarotReading(String sessionId, String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        String prompt = buildTarotReadingPrompt(question, spread, cards);

        Flux<String> responseFlux = chatClient.prompt()
                .system(PromptTemplates.SYSTEM_ROLE)
                .user(prompt)
                .stream()
                .content();

        return responseFlux.doOnComplete(() -> {
            DivinationSession session = sessionService.getSession(sessionId);
            if (session == null) return;
            
            StringBuilder fullResponse = new StringBuilder();
            responseFlux.subscribe(fullResponse::append);
            session.getConversationHistory().add(new ChatMessage("assistant", fullResponse.toString()));
            sessionService.saveSession(session);
        });
    }

    private String buildGuidancePrompt(DivinationSession session, String userMessage) {
        String coinResult = session.getCoinResult() != null 
                ? session.getCoinResult().getTheme() 
                : "未确定";
        
        return String.format(PromptTemplates.QUESTION_GUIDANCE, coinResult, userMessage);
    }

    private String buildInterpretationPrompt(DivinationSession session) {
        String coinResult = session.getCoinResult() != null 
                ? session.getCoinResult().getTheme() 
                : "未确定";
        
        String cards = session.getSelectedCards() != null 
                ? session.getSelectedCards().toString() 
                : "未抽牌";
        
        String question = session.getFinalQuestion() != null 
                ? session.getFinalQuestion() 
                : session.getUserQuestion();
        
        return String.format(PromptTemplates.TAROT_INTERPRETATION, coinResult, cards, question);
    }

    private String buildTarotReadingPrompt(String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        StringBuilder cardsInfo = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            cardsInfo.append(String.format("位置%d：%s(%s)，%s\n", 
                i + 1, card.getNameCn(), card.getName(), 
                card.isUpright() ? "正位" : "逆位"));
        }

        String spreadName = spread != null ? spread.getName() : "未知牌阵";

        return String.format(PromptTemplates.TAROT_READING, spreadName, cardsInfo.toString(), question);
    }
}

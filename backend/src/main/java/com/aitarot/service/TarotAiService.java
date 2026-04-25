package com.aitarot.service;

import com.aitarot.model.ChatMessage;
import com.aitarot.model.DivinationSession;
import com.aitarot.prompt.PromptTemplates;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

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
}

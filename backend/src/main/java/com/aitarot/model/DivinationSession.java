package com.aitarot.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DivinationSession {
    private String sessionId;
    private CoinResult coinResult;
    private List<TarotCard> selectedCards;
    private String userQuestion;
    private String finalQuestion;
    private List<ChatMessage> conversationHistory;

    public DivinationSession(String sessionId) {
        this.sessionId = sessionId;
        this.conversationHistory = new ArrayList<>();
    }
}

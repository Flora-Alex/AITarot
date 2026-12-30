package com.aitarot.model.dto;

import com.aitarot.model.ChatMessage;
import com.aitarot.model.TarotCard;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {
    private String question;
    private TarotReadingRequest.SpreadInfo spread;
    private List<TarotCard> cards;
    private List<ChatMessage> history;
    private String message;
}

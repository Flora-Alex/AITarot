package com.aitarot.model.dto;

import com.aitarot.model.ChatMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class ChatRequest extends TarotReadingRequest {
    private List<ChatMessage> history;
    private String message;
}

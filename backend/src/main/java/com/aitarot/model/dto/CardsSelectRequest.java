package com.aitarot.model.dto;

import com.aitarot.model.TarotCard;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardsSelectRequest {
    private String sessionId;
    private List<TarotCard> cards;
}

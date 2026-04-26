package com.aitarot.model.dto;

import com.aitarot.model.TarotCard;
import lombok.Data;

import java.util.List;

@Data
public class TarotReadingRequest {
    private String sessionId;
    private String question;
    private SpreadInfo spread;
    private List<TarotCard> cards;

    @Data
    public static class SpreadInfo {
        private String id;
        private String name;
        private Integer cardCount;
        private String subtitle;
    }
}

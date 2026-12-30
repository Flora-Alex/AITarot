package com.aitarot.model.dto;

import com.aitarot.model.TarotCard;
import lombok.Data;

import java.util.List;

@Data
public class TarotReadingRequest {
    private String question;
    private SpreadInfo spread;
    private List<TarotCard> cards;
    /** 选择 A、选择 B，只有二选一牌阵才有 */
    private String optionA;
    private String optionB;

    @Data
    public static class SpreadInfo {
        private String id;
        private String name;
        private Integer cardCount;
        private String subtitle;
    }
}

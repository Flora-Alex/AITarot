package com.aitarot.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoinResult {
    private boolean isHeads;
    private String theme;

    public static CoinResult random() {
        boolean heads = Math.random() > 0.5;
        return new CoinResult(heads, heads ? "行动指导" : "内心情感");
    }
}

package com.aitarot.model;

import java.util.HashMap;
import java.util.Map;

public class SpreadPositionMeanings {

    private static final Map<String, String[]> POSITION_MEANINGS = new HashMap<>();

    static {
        // 三张牌解析法
        POSITION_MEANINGS.put("three-card", new String[]{
            "过去 - 事情的起源和背景，过去的经历和影响",
            "现在 - 当前的状况和能量，现在所面对的局面",
            "未来 - 趋势和可能性，如果继续下去的发展"
        });

        // 爱情大十字
        POSITION_MEANINGS.put("love-cross", new String[]{
            "你的心情 - 你在这段关系中的真实感受和想法",
            "对方的态度 - 从已知互动看到的对方态度",
            "现状 - 你们关系目前的实际状态",
            "周遭环境 - 外部的人和事对这段关系的影响，可以是帮忙、限制，也可以中性",
            "结果 - 关系的发展趋势和可能的结局"
        });
    }

    public static String getPositionMeaning(String spreadId, int positionIndex) {
        String[] meanings = POSITION_MEANINGS.get(spreadId);
        if (meanings != null && positionIndex >= 0 && positionIndex < meanings.length) {
            return meanings[positionIndex];
        }
        return "第" + (positionIndex + 1) + "位 - 牌面的基本含义";
    }

    public static boolean hasSpreadDefinition(String spreadId) {
        return POSITION_MEANINGS.containsKey(spreadId);
    }
}

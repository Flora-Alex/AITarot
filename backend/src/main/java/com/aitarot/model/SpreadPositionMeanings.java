package com.aitarot.model;

import java.util.List;
import java.util.Map;

/**
 * 每个牌阵的名字和牌位含义，牌位的顺序就是前端传牌的顺序
 */
public class SpreadPositionMeanings {

    public static final String TWO_CHOICE = "two-choice";

    private record Spread(String name, List<String> positions) {}

    private static final Map<String, Spread> SPREADS = Map.of(
        "single", new Spread("单张主题", List.of(
            "主题 - 就这件事，现在最值得留心什么"
        )),
        "three-card", new Spread("三张牌 · 时间之流", List.of(
            "过去 - 事情的起源和背景，过去的经历和影响",
            "现在 - 当前的状况和能量，现在所面对的局面",
            "未来 - 趋势和可能性，如果继续下去的发展"
        )),
        "situation-obstacle-advice", new Spread("三张牌 · 现状、阻碍、建议", List.of(
            "现状 - 事情现在走到哪一步",
            "阻碍 - 是什么把现状卡住了",
            "建议 - 能处理这个阻碍的做法"
        )),
        TWO_CHOICE, new Spread("二选一", List.of(
            "当前处境 - 用户站在两条路前的处境",
            "A 的近期 - 选 A 的话，接下来先碰到的情况",
            "A 的长远 - 选 A 的话，照这样走下去的趋势",
            "B 的近期 - 选 B 的话，接下来先碰到的情况",
            "B 的长远 - 选 B 的话，照这样走下去的趋势"
        )),
        "love-cross", new Spread("爱情大十字", List.of(
            "自己的心情 - 用户在这段关系中的感受和想法",
            "对方的态度 - 从已知互动看到的对方态度",
            "彼此现在的状况 - 两个人的关系目前的实际状态",
            "周遭的环境 - 外部的人和事对这段关系的影响，可以是帮忙、限制，也可以中性",
            "关系的结果 - 照现在这样下去的发展趋势"
        ))
    );

    public static boolean hasSpreadDefinition(String spreadId) {
        return spreadId != null && SPREADS.containsKey(spreadId);
    }

    public static String getSpreadName(String spreadId) {
        return SPREADS.get(spreadId).name();
    }

    public static int getCardCount(String spreadId) {
        return SPREADS.get(spreadId).positions().size();
    }

    public static String getPositionMeaning(String spreadId, int positionIndex) {
        return SPREADS.get(spreadId).positions().get(positionIndex);
    }
}

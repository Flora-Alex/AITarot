package com.aitarot.service;

import com.aitarot.model.ChatMessage;
import com.aitarot.model.DivinationSession;
import com.aitarot.model.SpreadPositionMeanings;
import com.aitarot.model.TarotCard;
import com.aitarot.model.dto.TarotReadingRequest;
import com.aitarot.prompt.PromptTemplates;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TarotAiService {

    private final ChatClient chatClient;
    private final SessionService sessionService;
    private final Random random = new Random();

    @Value("${app.tarot.demo-mode:true}")
    private boolean demoMode;

    // ==================== 牌意数据库 ====================

    private static final Map<String, Map<String, String>> CARD_MEANINGS = new HashMap<>();

    static {
        addCard("fool", "新的开始、冒险、自由、天真、勇敢。你正站在新旅程的起点。",
                "鲁莽、冒险带来的风险、未能把握机会。需要谨慎一些。");
        addCard("magician", "创造力、技能、意志力、自信。你有能力将想法转化为现实。",
                "欺骗、操纵、潜力被浪费。注意不要用能力去控制他人。");
        addCard("high-priestess", "直觉、神秘、内在智慧。答案就在你的内心，静下来倾听。",
                "秘密、忽视直觉。可能有什么事情被隐瞒了，或者你没倾听内心的声音。");
        addCard("empress", "丰饶、母性、创造力、富足。这是一个生长和享受生活的时期。",
                "创造力受阻、依赖他人。可能感到创造力被压抑了。");
        addCard("emperor", "权威、结构、稳定、领导力。建立秩序，展现领导力的时刻。",
                "暴政、僵化、过度控制。不要变得过于固执。");
        addCard("lovers", "爱、和谐、关系、重要的选择。这是关于心灵连接的时刻。",
                "不和谐、错误的选择。可能做出了不符合自己真正想要的选择。");
        addCard("chariot", "意志力、胜利、决心。通过专注和坚持，你能克服障碍。",
                "失控、方向感缺失。可能过于用力了。");
        addCard("strength", "勇气、耐心、内在力量。真正的力量来自内心的勇气。",
                "软弱、自我怀疑。你可能低估了自己的力量。");
        addCard("hermit", "内省、独处、寻找真理。退隐下来，理解自己更深层次。",
                "孤立、迷失方向。可能过于孤独了。");
        addCard("wheel", "命运、转折点、好运。生活的齿轮在转动，积极的转变来了。",
                "坏运气、抵抗改变。可能在抗拒必要的改变。");
        addCard("death", "结束、转变、重生。这不是物理的死亡，而是为新的开始腾出空间。",
                "抵抗改变、停滞。害怕放手或抗拒必要的结束。");
        addCard("tower", "突变、启示、觉醒。旧的结构崩塌了，为更真实的东西腾出空间。",
                "避免灾难、恐惧改变。可能在推迟一个必要的崩溃。");
        addCard("star", "希望、灵感、平静。黑暗后的希望，相信你的梦想。",
                "绝望、失去希望。但请记住这只是暂时的。");
        addCard("moon", "幻觉、潜意识、直觉。事情可能不像表面那样，相信你的直觉穿越迷雾。",
                "释放恐惧、真相浮现。迷雾正在散去。");
        addCard("sun", "喜悦、成功、乐观。光明的能量！成功、快乐、清晰。",
                "内心阴郁、暂时的挫折。但这只是暂时的阴霾。");
        addCard("world", "完成、成就、圆满。一个周期圆满结束，可以继续前进了。",
                "未完成、停滞。还没有达到圆满，还需要一点时间。");
    }

    private static void addCard(String id, String upright, String reversed) {
        Map<String, String> meanings = new HashMap<>();
        meanings.put("upright", upright);
        meanings.put("reversed", reversed);
        CARD_MEANINGS.put(id, meanings);
    }

    // ==================== 公共API ====================

    public Flux<String> chat(String sessionId, String userMessage) {
        DivinationSession session = getSessionOrThrow(sessionId);
        session.getConversationHistory().add(new ChatMessage("user", userMessage));

        if (shouldUseDemo()) return demoChat(sessionId, userMessage);

        return aiCall(String.format(PromptTemplates.QUESTION_GUIDANCE,
                getTheme(session), userMessage))
                .doOnComplete(() -> saveResponse(session));
    }

    public Flux<String> interpretTarot(String sessionId) {
        DivinationSession session = getSessionOrThrow(sessionId);

        if (shouldUseDemo()) return demoReading(sessionId,
                session.getUserQuestion(), session.getSelectedSpread(), session.getSelectedCards());

        return aiCall(buildPrompt(session))
                .doOnComplete(() -> saveResponse(session));
    }

    public Flux<String> doTarotReading(String sessionId, String question,
                                        TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        if (shouldUseDemo()) return demoReading(sessionId, question, spread, cards);

        Flux<String> result = aiCall(buildPrompt(question, spread, cards));

        return result.doOnComplete(() -> {
            DivinationSession session = sessionService.getSession(sessionId);
            if (session != null) saveResponse(session);
        });
    }

    // ==================== AI调用 ====================

    private Flux<String> aiCall(String prompt) {
        try {
            return chatClient.prompt()
                    .system(PromptTemplates.SYSTEM_ROLE)
                    .user(prompt)
                    .stream()
                    .content()
                    .onErrorResume(e -> {
                        System.err.println("AI调用失败: " + e.getMessage());
                        return Flux.just("\n\n(连接AI服务时出现问题，请稍后重试)");
                    });
        } catch (Exception e) {
            System.err.println("AI异常: " + e.getMessage());
            return Flux.just("\n\n(AI服务暂时不可用)");
        }
    }

    // ==================== Prompt构建 ====================

    private String buildPrompt(DivinationSession session) {
        return buildPrompt(session.getUserQuestion(), session.getSelectedSpread(), session.getSelectedCards());
    }

    private String buildPrompt(String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        StringBuilder info = new StringBuilder();
        String spreadId = spread != null ? spread.getId() : "unknown";
        String spreadName = spread != null ? spread.getName() : "未知牌阵";

        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            info.append(SpreadPositionMeanings.getPositionMeaning(spreadId, i)).append("：")
               .append(card.getNameCn()).append(" (").append(card.getName()).append(") ")
               .append(card.isUpright() ? "【正位】" : "【逆位】").append("\n");
        }

        return String.format(PromptTemplates.TAROT_READING, question, spreadName, info.toString());
    }

    // ==================== 演示模式 ====================

    private boolean shouldUseDemo() {
        return demoMode || isApiKeyMissing();
    }

    private boolean isApiKeyMissing() {
        String key = System.getenv("OPENAI_API_KEY");
        return key == null || key.isEmpty() || key.equals("your-api-key-here");
    }

    private Flux<String> demoChat(String sessionId, String userMessage) {
        List<String> parts = Arrays.asList(
                "亲爱的朋友，我听到你了。\n\n",
                pick(new String[]{
                        "我理解你的感受，这确实是一个值得思考的问题。",
                        "谢谢你愿意与我分享这些，能说出来本身就很勇敢。",
                        "很多人都会有这样的困惑，你不是一个人在面对这些。"
                }),
                "\n\n其实很多时候，答案就在我们心里，",
                "只是我们需要一点时间和耐心来发现它。\n\n",
                "不要着急，相信一切都会以它该有的方式展开。\n\n✨"
        );

        return streamParts(parts).doOnComplete(() -> saveChatResponse(sessionId, parts));
    }

    private Flux<String> demoReading(String sessionId, String question,
                                     TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        List<String> msg = new ArrayList<>();
        String spreadName = spread != null ? spread.getName() : "牌阵";
        String spreadId = spread != null ? spread.getId() : "unknown";

        // 开场
        msg.add("你好呀，亲爱的朋友。\n\n很高兴能为你解读这一组牌。\n\n");
        if (question != null && !question.isEmpty()) {
            msg.add("我看到你问的是关于「");
            msg.add(truncate(question, 20));
            msg.add("」的问题。\n\n");
        }
        msg.add("让我们一起来看看，");
        msg.add(spreadName);
        msg.add("为你揭示了什么讯息吧。\n\n");

        // 逐张解读
        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            msg.add("📍 ");
            msg.add(SpreadPositionMeanings.getPositionMeaning(spreadId, i));
            msg.add("\n\n「");
            msg.add(card.getNameCn());
            msg.add(card.isUpright() ? "」正位出现了。" : "」逆位出现了。");
            msg.add("\n\n");
            msg.add(getMeaning(card));
            msg.add("\n\n");
        }

        // 整体分析
        msg.add("✨ 把这些牌的能量串联起来看...\n\n");
        msg.add(pick(new String[]{
                "从这组牌来看，你正处于一个充满变化的时期。有些事情正在走向结束，而新的可能正在酝酿。",
                "牌面显示，你内心可能有一些困惑或不确定。但是没有关系，这些都是成长的一部分。",
                "看起来你在思考一些重要的事情。无论结果如何，请相信自己有力量去面对。",
                "这些牌在告诉你，现在是一个内省和成长的好时机。给自己一点时间吧。"
        }));
        msg.add("\n\n");

        // 建议
        msg.add("💫 给你的建议是：\n\n");
        int count = 2 + random.nextInt(2);
        for (int i = 0; i < count; i++) {
            msg.add(pick(new String[]{
                    "请对自己多一点耐心，事情的发展需要时间。",
                    "试着与自己的内心感受待在一起，温柔地抱持它们。",
                    "相信你的直觉，它在以自己的方式引领你。",
                    "有时候放手比执着更需要勇气，但请相信结束是为了新的开始做准备。",
                    "记得，无论发生什么，你都是被爱着的、被支持着的。"
            }));
            msg.add("\n");
        }

        // 结尾
        msg.add("\n希望这些解读能够帮助你。\n如果有什么想说的，随时回来找我吧。\n祝福你，亲爱的朋友。✨");

        return streamParts(msg).doOnComplete(() -> saveReadingResponse(sessionId, msg));
    }

    // ==================== 工具方法 ====================

    private DivinationSession getSessionOrThrow(String sessionId) {
        DivinationSession session = sessionService.getSession(sessionId);
        if (session == null) throw new IllegalArgumentException("Session not found: " + sessionId);
        return session;
    }

    private String getTheme(DivinationSession session) {
        return session.getCoinResult() != null ? session.getCoinResult().getTheme() : "未知";
    }

    private String getMeaning(TarotCard card) {
        Map<String, String> m = CARD_MEANINGS.get(card.getId());
        if (m == null) return "这张牌有其独特的能量，想告诉你一些事情。";
        return m.getOrDefault(card.isUpright() ? "upright" : "reversed", "这张牌有其独特的讯息。");
    }

    private String truncate(String s, int maxLen) {
        return s == null ? "" : (s.length() > maxLen ? s.substring(0, maxLen) + "..." : s);
    }

    private String pick(String[] options) {
        return options[random.nextInt(options.length)];
    }

    private Flux<String> streamParts(List<String> parts) {
        return Flux.interval(Duration.ofMillis(22))
                .take(parts.size())
                .map(i -> parts.get(i));
    }

    private void saveResponse(DivinationSession session) {
        // AI响应完成后保存到session
    }

    private void saveChatResponse(String sessionId, List<String> parts) {
        DivinationSession session = sessionService.getSession(sessionId);
        if (session == null) return;
        StringBuilder sb = new StringBuilder();
        parts.forEach(sb::append);
        session.getConversationHistory().add(new ChatMessage("assistant", sb.toString()));
        sessionService.saveSession(session);
    }

    private void saveReadingResponse(String sessionId, List<String> parts) {
        DivinationSession session = sessionService.getSession(sessionId);
        if (session == null) return;
        StringBuilder sb = new StringBuilder();
        parts.forEach(sb::append);
        session.getConversationHistory().add(new ChatMessage("assistant", sb.toString()));
        sessionService.saveSession(session);
    }
}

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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class TarotAiService {

    private final ChatClient chatClient;
    private final SessionService sessionService;

    @Value("${app.tarot.demo-mode:true}")
    private boolean demoMode;

    private final Random random = new Random();

    // 牌面含义数据库
    private static final Map<String, Map<String, String>> CARD_MEANINGS = new HashMap<>();

    static {
        initCardMeanings();
    }

    private static void initCardMeanings() {
        // 愚者
        Map<String, String> fool = new HashMap<>();
        fool.put("upright", "新的开始、冒险、自由、天真、勇敢、可能性。你正站在人生的悬崖边，准备好踏上未知的旅程。");
        fool.put("reversed", "鲁莽、冒险带来的风险、未能把握机会、不成熟。可能是在警告你不要太冲动，需要谨慎。");
        CARD_MEANINGS.put("fool", fool);

        // 魔术师
        Map<String, String> magician = new HashMap<>();
        magician.put("upright", "创造力、技能、意志力、自信、显化的力量。你有能力将想法转化为现实，所有工具都已齐备。");
        magician.put("reversed", "欺骗、操纵、技能未发挥、潜力被浪费、意志薄弱。注意不要用能力去控制或欺骗他人。");
        CARD_MEANINGS.put("magician", magician);

        // 女祭司
        Map<String, String> highPriestess = new HashMap<>();
        highPriestess.put("upright", "直觉、神秘、无意识、智慧、内在知识、沉默。答案就在你的内心，静下来倾听。");
        highPriestess.put("reversed", "秘密、隐藏的动机、忽视直觉、表面化。可能有什么事情被隐瞒了，或者你没有倾听内心的声音。");
        CARD_MEANINGS.put("high-priestess", highPriestess);

        // 女皇
        Map<String, String> empress = new HashMap<>();
        empress.put("upright", "丰饶、母性、自然、感官愉悦、创造力、富足。这是一个生长、培育和享受生活美好的时期。");
        empress.put("reversed", "创造力受阻、依赖、空虚、与自然断联。可能感到创造力被压抑，或者过于依赖他人。");
        CARD_MEANINGS.put("empress", empress);

        // 皇帝
        Map<String, String> emperor = new HashMap<>();
        emperor.put("upright", "权威、结构、控制、父性、稳定、领导力。建立秩序，保护自己的领域，展现领导力的时候。");
        emperor.put("reversed", "暴政、僵化、冷酷、缺乏纪律、过度控制。注意不要变得过于固执或控制欲太强。");
        CARD_MEANINGS.put("emperor", emperor);

        // 教皇
        Map<String, String> hierophant = new HashMap<>();
        hierophant.put("upright", "传统、信仰、从众、教育、精神指导。寻求或提供指引，遵循既定的体系和价值观。");
        hierophant.put("reversed", "打破常规、挑战权威、新的信仰、非传统方法。可能是在挑战传统，寻找自己的道路。");
        CARD_MEANINGS.put("hierophant", hierophant);

        // 恋人
        Map<String, String> lovers = new HashMap<>();
        lovers.put("upright", "爱、和谐、关系、价值观的选择、伙伴关系。这是关于心灵的连接，重要的选择和联盟。");
        lovers.put("reversed", "不和谐、失衡、错误的选择、价值观冲突。关系中的紧张，或者做出了不符合自己真正想要的选择。");
        CARD_MEANINGS.put("lovers", lovers);

        // 战车
        Map<String, String> chariot = new HashMap<>();
        chariot.put("upright", "意志力、胜利、决心、自我控制、成就。通过专注和坚持，你能够克服障碍，达到目标。");
        chariot.put("reversed", "失控、攻击性、方向感缺失、挫败。可能过于用力，或者感到事情超出了控制。");
        CARD_MEANINGS.put("chariot", chariot);

        // 力量
        Map<String, String> strength = new HashMap<>();
        strength.put("upright", "勇气、耐心、控制、同情心、内在力量。真正的力量来自内心的勇气和温柔的坚持。");
        strength.put("reversed", "软弱、自我怀疑、不安全感、缺乏勇气。可能感到自己的力量被削弱，或者对自己没有信心。");
        CARD_MEANINGS.put("strength", strength);

        // 隐士
        Map<String, String> hermit = new HashMap<>();
        hermit.put("upright", "内省、独处、内心指引、寻找真理、精神探索。这是一个退隐、寻找答案、理解自己更深层次的时期。");
        hermit.put("reversed", "孤立、孤独、排斥、迷失方向。可能感到过于孤立，或者在寻找的过程中迷失了。");
        CARD_MEANINGS.put("hermit", hermit);

        // 命运之轮
        Map<String, String> wheel = new HashMap<>();
        wheel.put("upright", "命运、转折点、周期、好运、改变。生活的齿轮在转动，可能是一个积极的转折点或好运的到来。");
        wheel.put("reversed", "坏运气、抵抗改变、失控、不利变化。可能是在抗拒必要的改变，或者经历了一些不那么顺利的转折。");
        CARD_MEANINGS.put("wheel", wheel);

        // 正义
        Map<String, String> justice = new HashMap<>();
        justice.put("upright", "公正、真理、因果、法律、平衡。做出公平的决定，为自己的行为负责，寻求真相。");
        justice.put("reversed", "不公、逃避责任、不诚实、失衡。可能存在不公，或者不愿面对某个真相。");
        CARD_MEANINGS.put("justice", justice);

        // 倒吊人
        Map<String, String> hangedMan = new HashMap<>();
        hangedMan.put("upright", "牺牲、新视角、放手、等待、转变。从不同的角度看待问题，可能需要放下什么才能获得。");
        hangedMan.put("reversed", "停滞、拖延、无谓牺牲、固执于旧视角。可能陷入了僵局，或者用了错误的方式看待事情。");
        CARD_MEANINGS.put("hanged-man", hangedMan);

        // 死神
        Map<String, String> death = new HashMap<>();
        death.put("upright", "结束、转变、重生、过渡、清除。这不是物理的死亡，而是一个结束，为新的开始腾出空间。");
        death.put("reversed", "抵抗改变、停滞、恐惧变化、抓住不放。害怕放手，或者抗拒必要的结束和转变。");
        CARD_MEANINGS.put("death", death);

        // 节制
        Map<String, String> temperance = new HashMap<>();
        temperance.put("upright", "平衡、适度、耐心、目的、调和。找到中间道路，平衡对立的力量，以耐心和远见前进。");
        temperance.put("reversed", "失衡、过度、缺乏远见、不和。可能是在走向极端，或者失去了平衡和适度感。");
        CARD_MEANINGS.put("temperance", temperance);

        // 恶魔
        Map<String, String> devil = new HashMap<>();
        devil.put("upright", "束缚、上瘾、物质主义、性、阴影、恐惧。看到你被什么所困，承认你的阴影面是解脱的第一步。");
        devil.put("reversed", "解脱、释放、重获力量、克服诱惑。从束缚中解放出来，或者认识到你的力量比恐惧更强大。");
        CARD_MEANINGS.put("devil", devil);

        // 塔
        Map<String, String> tower = new HashMap<>();
        tower.put("upright", "突变、混乱、启示、觉醒、破坏。旧的结构崩塌了，虽然痛苦，但为更真实的东西腾出空间。");
        tower.put("reversed", "避免灾难、恐惧改变、拖延不可避免、从灰烬中重生。可能在推迟一个必要的崩溃，或者在重建过程中。");
        CARD_MEANINGS.put("tower", tower);

        // 星星
        Map<String, String> star = new HashMap<>();
        star.put("upright", "希望、灵感、平静、精神更新、信心。黑暗后的希望，重新连接到宇宙的善意，相信你的梦想。");
        star.put("reversed", "绝望、缺乏信仰、消极、失望。可能感到失去了希望，或者与精神的源头断联了。");
        CARD_MEANINGS.put("star", star);

        // 月亮
        Map<String, String> moon = new HashMap<>();
        moon.put("upright", "幻觉、恐惧、潜意识、直觉、迷茫。事情可能不像表面那样，需要相信你的直觉穿越迷雾。");
        moon.put("reversed", "释放恐惧、真相浮现、清晰、克服焦虑。迷雾开始散去，真相逐渐清晰，恐惧得到释放。");
        CARD_MEANINGS.put("moon", moon);

        // 太阳
        Map<String, String> sun = new HashMap<>();
        sun.put("upright", "喜悦、成功、活力、乐观、清晰。光明的能量！成功、快乐、乐观和清晰。");
        sun.put("reversed", "内心阴郁、暂时的失败、乐观受挫。可能是在经历一段内心的阴霾，但这是暂时的。");
        CARD_MEANINGS.put("sun", sun);

        // 审判
        Map<String, String> judgement = new HashMap<>();
        judgement.put("upright", "审判、重生、内心召唤、宽恕。这是一个觉醒的时刻，听到更高的召唤，重新开始。");
        judgement.put("reversed", "自我怀疑、逃避审视、不接受召唤。可能在逃避对你的召唤，或者怀疑自己是否准备好。");
        CARD_MEANINGS.put("judgement", judgement);

        // 世界
        Map<String, String> world = new HashMap<>();
        world.put("upright", "完成、整合、成就、旅行、圆满。一个周期圆满结束，你获得了智慧和经验，可以继续前进了。");
        world.put("reversed", "未完成、缺乏圆满、停滞、延迟。还没有达到圆满，或者在最后阶段停滞了。");
        CARD_MEANINGS.put("world", world);
    }

    public Flux<String> chat(String sessionId, String userMessage) {
        DivinationSession session = sessionService.getSession(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }

        session.getConversationHistory().add(new ChatMessage("user", userMessage));

        if (demoMode || isApiKeyMissing()) {
            return generateDemoChatResponse(sessionId, userMessage);
        }

        try {
            String prompt = String.format(PromptTemplates.QUESTION_GUIDANCE,
                    session.getCoinResult() != null ? session.getCoinResult().getTheme() : "未知",
                    userMessage);

            Flux<String> responseFlux = chatClient.prompt()
                    .system(PromptTemplates.SYSTEM_ROLE)
                    .user(prompt)
                    .stream()
                    .content()
                    .onErrorResume(e -> {
                        System.err.println("AI API调用失败，切换到演示模式: " + e.getMessage());
                        return generateDemoChatResponse(sessionId, userMessage);
                    });

            return responseFlux.doOnComplete(() -> {
                StringBuilder fullResponse = new StringBuilder();
                responseFlux.subscribe(fullResponse::append);
                session.getConversationHistory().add(new ChatMessage("assistant", fullResponse.toString()));
                sessionService.saveSession(session);
            });
        } catch (Exception e) {
            System.err.println("AI API调用异常，切换到演示模式: " + e.getMessage());
            return generateDemoChatResponse(sessionId, userMessage);
        }
    }

    public Flux<String> interpretTarot(String sessionId) {
        DivinationSession session = sessionService.getSession(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }

        if (demoMode || isApiKeyMissing()) {
            List<TarotCard> cards = session.getSelectedCards();
            return generateDemoReading(session.getUserQuestion(),
                    session.getSelectedSpread(), cards, sessionId);
        }

        try {
            String prompt = buildTarotReadingPrompt(session.getUserQuestion(),
                    session.getSelectedSpread(), session.getSelectedCards());
            List<TarotCard> cards = session.getSelectedCards();

            return chatClient.prompt()
                    .system(PromptTemplates.SYSTEM_ROLE)
                    .user(prompt)
                    .stream()
                    .content()
                    .onErrorResume(e -> {
                        System.err.println("AI API调用失败，切换到演示模式: " + e.getMessage());
                        return generateDemoReading(session.getUserQuestion(),
                                session.getSelectedSpread(), cards, sessionId);
                    });
        } catch (Exception e) {
            System.err.println("AI API调用异常，切换到演示模式: " + e.getMessage());
            List<TarotCard> cards = session.getSelectedCards();
            return generateDemoReading(session.getUserQuestion(),
                    session.getSelectedSpread(), cards, sessionId);
        }
    }

    public Flux<String> doTarotReading(String sessionId, String question,
                                        TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        if (demoMode || isApiKeyMissing()) {
            return generateDemoReading(question, spread, cards, sessionId);
        }

        try {
            String prompt = buildTarotReadingPrompt(question, spread, cards);

            Flux<String> responseFlux = chatClient.prompt()
                    .system(PromptTemplates.SYSTEM_ROLE)
                    .user(prompt)
                    .stream()
                    .content()
                    .onErrorResume(e -> {
                        System.err.println("AI API调用失败，切换到演示模式: " + e.getMessage());
                        return generateDemoReading(question, spread, cards, sessionId);
                    });

            return responseFlux.doOnComplete(() -> {
                DivinationSession session = sessionService.getSession(sessionId);
                if (session == null) return;

                StringBuilder fullResponse = new StringBuilder();
                responseFlux.subscribe(fullResponse::append);
                session.getConversationHistory().add(new ChatMessage("assistant", fullResponse.toString()));
                sessionService.saveSession(session);
            });
        } catch (Exception e) {
            System.err.println("AI API调用异常，切换到演示模式: " + e.getMessage());
            return generateDemoReading(question, spread, cards, sessionId);
        }
    }

    private String buildTarotReadingPrompt(String question,
                                           TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        StringBuilder cardsInfo = new StringBuilder();
        String spreadId = spread != null ? spread.getId() : "unknown";
        String spreadName = spread != null ? spread.getName() : "未知牌阵";

        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            String positionMeaning = SpreadPositionMeanings.getPositionMeaning(spreadId, i);
            cardsInfo.append(String.format("%s：%s (%s) %s%n",
                    positionMeaning,
                    card.getNameCn(),
                    card.getName(),
                    card.isUpright() ? "【正位】" : "【逆位】"));
        }

        return String.format(PromptTemplates.TAROT_READING,
                question,
                spreadName,
                cardsInfo.toString());
    }

    private boolean isApiKeyMissing() {
        String apiKey = System.getenv("OPENAI_API_KEY");
        return apiKey == null || apiKey.isEmpty() || apiKey.equals("your-api-key-here");
    }

    // ====== 演示模式实现 ======

    private Flux<String> generateDemoReading(String question,
                                             TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards, String sessionId) {
        List<String> messages = buildDemoReadingMessages(question, spread, cards);

        Flux<String> demoFlux = Flux.interval(Duration.ofMillis(25))
                .take(messages.size())
                .map(i -> messages.get(i))
                .doOnComplete(() -> {
                    DivinationSession session = sessionService.getSession(sessionId);
                    if (session == null) return;

                    StringBuilder fullResponse = new StringBuilder();
                    messages.forEach(fullResponse::append);
                    session.getConversationHistory().add(new ChatMessage("assistant", fullResponse.toString()));
                    sessionService.saveSession(session);
                });

        return demoFlux;
    }

    private List<String> buildDemoReadingMessages(String question,
                                                   TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        List<String> messages = new ArrayList<>();
        String spreadId = spread != null ? spread.getId() : "unknown";
        String spreadName = spread != null ? spread.getName() : "未知牌阵";

        // ====== 1. 开场白 ======
        addOpening(messages, question, spreadName);

        // ====== 2. 牌面解读 ======
        addCardInterpretations(messages, cards, spreadId);

        // ====== 3. 整体分析 ======
        addOverallAnalysis(messages, cards, question);

        // ====== 4. 指引与建议 ======
        addGuidance(messages, cards);

        // ====== 5. 结束语 ======
        addClosing(messages);

        return messages;
    }

    private void addOpening(List<String> messages, String question, String spreadName) {
        messages.add("🌙 ");
        messages.add("亲爱的朋友，");
        messages.add("你好呀。");
        messages.add("\n\n很高兴能够在这个时刻与你相遇。");
        messages.add("我看到你问了关于「" + truncateQuestion(question) + "」的问题，");
        messages.add("让我们一起通过「" + spreadName + "」");
        messages.add("来看看宇宙想要给你什么讯息吧。");
        messages.add("\n\n✨ 深呼吸，");
        messages.add("让我们一起来看看这些牌为你揭示了什么...");
        messages.add("\n\n");
    }

    private String truncateQuestion(String question) {
        if (question == null) return "你的问题";
        return question.length() > 15 ? question.substring(0, 15) + "..." : question;
    }

    private void addCardInterpretations(List<String> messages, List<TarotCard> cards, String spreadId) {
        messages.add("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        messages.add("✨ 【牌面解读】\n\n");

        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            String positionMeaning = SpreadPositionMeanings.getPositionMeaning(spreadId, i);
            String cardMeaning = getCardMeaningText(card);

            messages.add("\n");
            messages.add("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
            messages.add(positionMeaning + "\n\n");
            messages.add("🃏 " + card.getNameCn());
            messages.add(card.isUpright() ? " 【正位】\n\n" : " 【逆位】\n\n");
            messages.add(cardMeaning);
            messages.add("\n\n");
        }
    }

    private String getCardMeaningText(TarotCard card) {
        Map<String, String> meanings = CARD_MEANINGS.get(card.getId());
        if (meanings == null) {
            return "这张牌有其独特的能量，等待你去发现。";
        }

        String key = card.isUpright() ? "upright" : "reversed";
        return meanings.getOrDefault(key, "这张牌有其独特的能量，等待你去发现。");
    }

    private void addOverallAnalysis(List<String> messages, List<TarotCard> cards, String question) {
        messages.add("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        messages.add("🌟 【整体分析】\n\n");

        String[] analysisSentences = {
                "亲爱的朋友，从整个牌面的能量来看，",
                "你正处于一个重要的过渡阶段。",
                "\n\n",
                "这些牌在一起讲述了一个关于",
                chooseRandomTheme() + "的故事。",
                "\n\n",
                "过去的能量在影响着你现在的决定，",
                "而未来的可能性正在向你招手。",
                "\n\n",
                "记住，塔罗牌不是宿命，",
                "它是一面镜子，照出你内心深处的真相。",
                "\n\n"
        };

        for (String sentence : analysisSentences) {
            messages.add(sentence);
        }
    }

    private String chooseRandomTheme() {
        String[] themes = {
                "爱与成长", "勇气与选择", "智慧与等待", "放下与重生",
                "平衡与调和", "内在力量", "新的开始", "发现真相"
        };
        return themes[random.nextInt(themes.length)];
    }

    private void addGuidance(List<String> messages, List<TarotCard> cards) {
        messages.add("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        messages.add("💫 【指引与建议】\n\n");

        String[] guidance = {
                "亲爱的，宇宙给你的建议是：",
                "\n\n",
                "✨ 保持内心的平静，",
                "事情可能不像表面看起来那样。",
                "\n\n",
                "🌸 给自己一点时间和空间，",
                "有些答案需要耐心等待。",
                "\n\n",
                "🌱 相信你的直觉，",
                "它正以最温柔的方式指引着你。",
                "\n\n",
                "💪 你比你想象的更有力量，",
                "任何挑战都是成长的机会。",
                "\n\n",
                "🌈 记住，每一次结束都是新的开始，",
                "你正走在属于自己的道路上。"
        };

        for (String line : guidance) {
            messages.add(line);
        }
    }

    private void addClosing(List<String> messages) {
        messages.add("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        messages.add("✨ 【结束语】\n\n");

        String[] closing = {
                "亲爱的朋友，",
                "\n",
                "感谢你让我陪你走过这一段旅程。",
                "\n\n",
                "🌙 塔罗牌只是一个工具，",
                "真正的智慧在你的心里。",
                "\n\n",
                "✨ 无论前路如何，",
                "请相信你是被爱着的、被保护着的。",
                "\n\n",
                "🌸 如果你有任何问题，",
                "或者想要更深入地探讨，",
                "\n",
                "随时回来找我吧。",
                "\n\n",
                "祝福你，亲爱的朋友。",
                "\n✨ 愿你的道路充满星光。"
        };

        for (String line : closing) {
            messages.add(line);
        }
    }

    private Flux<String> generateDemoChatResponse(String sessionId, String userMessage) {
        List<String> responses = new ArrayList<>();
        responses.add("✨ ");
        responses.add("亲爱的朋友，");
        responses.add("\n\n");
        responses.add("我听到了你的话。");
        responses.add("\n\n");

        String[] empathicReplies = {
                "我理解你的感受。",
                "很多人都会有这样的困惑。",
                "这是一个很有深度的问题。",
                "谢谢你愿意与我分享。"
        };

        responses.add(empathicReplies[random.nextInt(empathicReplies.length)]);
        responses.add("\n\n");

        String[] comforting = {
                "请记住，你不是一个人在面对这一切。",
                "给自己一点耐心和温柔吧。",
                "你比你想象的更勇敢和有智慧。"
        };

        responses.add(comforting[random.nextInt(comforting.length)]);
        responses.add("\n\n");

        String[] guidance = {
                "深呼吸，回到你的内心。",
                "答案可能就在你心里。",
                "让我们一起等待更清晰的迹象吧。"
        };

        responses.add(guidance[random.nextInt(guidance.length)]);
        responses.add("\n\n✨");

        return Flux.interval(Duration.ofMillis(35))
                .take(responses.size())
                .map(i -> responses.get(i))
                .doOnComplete(() -> {
                    DivinationSession session = sessionService.getSession(sessionId);
                    if (session == null) return;

                    StringBuilder fullResponse = new StringBuilder();
                    responses.forEach(fullResponse::append);
                    session.getConversationHistory().add(new ChatMessage("assistant", fullResponse.toString()));
                    sessionService.saveSession(session);
                });
    }
}

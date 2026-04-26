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

    private static final Map<String, Map<String, String>> CARD_MEANINGS = new HashMap<>();

    static {
        initCardMeanings();
    }

    private static void initCardMeanings() {
        Map<String, String> fool = new HashMap<>();
        fool.put("upright", "新的开始、冒险、自由、天真、勇敢、可能性。你正站在人生的悬崖边，准备好踏上未知的旅程。");
        fool.put("reversed", "鲁莽、冒险带来的风险、未能把握机会、不成熟。可能是在警告你不要太冲动，需要谨慎。");
        CARD_MEANINGS.put("fool", fool);

        Map<String, String> magician = new HashMap<>();
        magician.put("upright", "创造力、技能、意志力、自信、显化的力量。你有能力将想法转化为现实，所有工具都已齐备。");
        magician.put("reversed", "欺骗、操纵、技能未发挥、潜力被浪费、意志薄弱。注意不要用能力去控制或欺骗他人。");
        CARD_MEANINGS.put("magician", magician);

        Map<String, String> highPriestess = new HashMap<>();
        highPriestess.put("upright", "直觉、神秘、无意识、智慧、内在知识、沉默。答案就在你的内心，静下来倾听。");
        highPriestess.put("reversed", "秘密、隐藏的动机、忽视直觉、表面化。可能有什么事情被隐瞒了，或者你没有倾听内心的声音。");
        CARD_MEANINGS.put("high-priestess", highPriestess);

        Map<String, String> empress = new HashMap<>();
        empress.put("upright", "丰饶、母性、自然、感官愉悦、创造力、富足。这是一个生长、培育和享受生活美好的时期。");
        empress.put("reversed", "创造力受阻、依赖、空虚、与自然断联。可能感到创造力被压抑，或者过于依赖他人。");
        CARD_MEANINGS.put("empress", empress);

        Map<String, String> emperor = new HashMap<>();
        emperor.put("upright", "权威、结构、控制、父性、稳定、领导力。建立秩序，保护自己的领域，展现领导力的时候。");
        emperor.put("reversed", "暴政、僵化、冷酷、缺乏纪律、过度控制。注意不要变得过于固执或控制欲太强。");
        CARD_MEANINGS.put("emperor", emperor);

        Map<String, String> lovers = new HashMap<>();
        lovers.put("upright", "爱、和谐、关系、价值观的选择、伙伴关系。这是关于心灵的连接，重要的选择和联盟。");
        lovers.put("reversed", "不和谐、失衡、错误的选择、价值观冲突。关系中的紧张，或者做出了不符合自己真正想要的选择。");
        CARD_MEANINGS.put("lovers", lovers);

        Map<String, String> chariot = new HashMap<>();
        chariot.put("upright", "意志力、胜利、决心、自我控制、成就。通过专注和坚持，你能够克服障碍，达到目标。");
        chariot.put("reversed", "失控、攻击性、方向感缺失、挫败。可能过于用力，或者感到事情超出了控制。");
        CARD_MEANINGS.put("chariot", chariot);

        Map<String, String> strength = new HashMap<>();
        strength.put("upright", "勇气、耐心、控制、同情心、内在力量。真正的力量来自内心的勇气和温柔的坚持。");
        strength.put("reversed", "软弱、自我怀疑、不安全感、缺乏勇气。可能感到自己的力量被削弱，或者对自己没有信心。");
        CARD_MEANINGS.put("strength", strength);

        Map<String, String> hermit = new HashMap<>();
        hermit.put("upright", "内省、独处、内心指引、寻找真理、精神探索。这是一个退隐、寻找答案、理解自己更深层次的时期。");
        hermit.put("reversed", "孤立、孤独、排斥、迷失方向。可能感到过于孤立，或者在寻找的过程中迷失了。");
        CARD_MEANINGS.put("hermit", hermit);

        Map<String, String> wheel = new HashMap<>();
        wheel.put("upright", "命运、转折点、周期、好运、改变。生活的齿轮在转动，可能是一个积极的转折点或好运的到来。");
        wheel.put("reversed", "坏运气、抵抗改变、失控、不利变化。可能是在抗拒必要的改变，或者经历了一些不那么顺利的转折。");
        CARD_MEANINGS.put("wheel", wheel);

        Map<String, String> death = new HashMap<>();
        death.put("upright", "结束、转变、重生、过渡、清除。这不是物理的死亡，而是一个结束，为新的开始腾出空间。");
        death.put("reversed", "抵抗改变、停滞、恐惧变化、抓住不放。害怕放手，或者抗拒必要的结束和转变。");
        CARD_MEANINGS.put("death", death);

        Map<String, String> tower = new HashMap<>();
        tower.put("upright", "突变、混乱、启示、觉醒、破坏。旧的结构崩塌了，虽然痛苦，但为更真实的东西腾出空间。");
        tower.put("reversed", "避免灾难、恐惧改变、拖延不可避免、从灰烬中重生。可能在推迟一个必要的崩溃，或者在重建过程中。");
        CARD_MEANINGS.put("tower", tower);

        Map<String, String> star = new HashMap<>();
        star.put("upright", "希望、灵感、平静、精神更新、信心。黑暗后的希望，重新连接到宇宙的善意，相信你的梦想。");
        star.put("reversed", "绝望、缺乏信仰、消极、失望。可能感到失去了希望，或者与精神的源头断联了。");
        CARD_MEANINGS.put("star", star);

        Map<String, String> moon = new HashMap<>();
        moon.put("upright", "幻觉、恐惧、潜意识、直觉、迷茫。事情可能不像表面那样，需要相信你的直觉穿越迷雾。");
        moon.put("reversed", "释放恐惧、真相浮现、清晰、克服焦虑。迷雾开始散去，真相逐渐清晰，恐惧得到释放。");
        CARD_MEANINGS.put("moon", moon);

        Map<String, String> sun = new HashMap<>();
        sun.put("upright", "喜悦、成功、活力、乐观、清晰。光明的能量！成功、快乐、乐观和清晰。");
        sun.put("reversed", "内心阴郁、暂时的失败、乐观受挫。可能是在经历一段内心的阴霾，但这是暂时的。");
        CARD_MEANINGS.put("sun", sun);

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

    private Flux<String> generateDemoReading(String question,
                                             TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards, String sessionId) {
        List<String> messages = buildNaturalReadingMessage(question, spread, cards);

        Flux<String> demoFlux = Flux.interval(Duration.ofMillis(20))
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

    private List<String> buildNaturalReadingMessage(String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        List<String> messages = new ArrayList<>();
        String spreadName = spread != null ? spread.getName() : "牌阵";
        String spreadId = spread != null ? spread.getId() : "unknown";

        messages.add("你好呀，亲爱的朋友。");
        messages.add("\n\n");
        messages.add("很高兴能够为你解读这一组牌。");
        messages.add("\n\n");

        if (question != null && !question.isEmpty()) {
            messages.add("我看到你问的是关于「");
            messages.add(question.length() > 20 ? question.substring(0, 20) + "..." : question);
            messages.add("」的问题。");
            messages.add("\n\n");
        }

        messages.add("让我们一起来看看，");
        messages.add(spreadName);
        messages.add("为你揭示了什么讯息吧。");
        messages.add("\n\n\n");

        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            String positionMeaning = SpreadPositionMeanings.getPositionMeaning(spreadId, i);
            String cardMeaning = getCardMeaningText(card);

            if (i > 0) {
                messages.add("\n\n");
            }

            messages.add("📍 ");
            messages.add(positionMeaning);
            messages.add("\n\n");
            messages.add("「");
            messages.add(card.getNameCn());
            messages.add(card.isUpright() ? "」正位出现了。\n\n" : "」逆位出现了。\n\n");
            messages.add(cardMeaning);
            messages.add("\n\n");
        }

        messages.add("\n");
        messages.add("✨ 让我把这些牌的能量串联起来，为你做一个整体的解读吧。");
        messages.add("\n\n");

        List<String> themes = generateThemes(cards);
        for (String theme : themes) {
            messages.add(theme);
            messages.add("\n\n");
        }

        messages.add("💫 那么，给你的建议是什么呢？");
        messages.add("\n\n");

        List<String> suggestions = generateSuggestions(cards);
        for (String suggestion : suggestions) {
            messages.add(suggestion);
            messages.add("\n");
        }

        messages.add("\n\n");
        messages.add("希望这些解读能够帮助你。");
        messages.add("\n");
        messages.add("如果有什么想说的或者想问的，");
        messages.add("\n");
        messages.add("随时回来找我吧。");
        messages.add("\n");
        messages.add("祝福你，亲爱的朋友。");
        messages.add("✨");

        return messages;
    }

    private List<String> generateThemes(List<TarotCard> cards) {
        List<String> themes = new ArrayList<>();
        String[][] options = {
                {"从这组牌来看，你正处于一个充满变化的时期。",
                 "有些事情正在走向结束，而新的可能正在酝酿。"},

                {"牌面显示，你内心可能有一些困惑或不确定。",
                 "但是没有关系，这些都是正常的过程。"},

                {"看起来，你在思考一些重要的事情。",
                 "可能关于关系，也可能关于你未来的方向。"},

                {"这些牌在告诉你，现在是一个内省和成长的好时机。",
                 "有些事情需要时间来发展，不要太急。"},

                {"从能量上看，有些旧的模式正在离开你，",
                 "这是为了给新的能量腾出空间。"}
        };

        int choice = random.nextInt(options.length);
        themes.add(options[choice][0]);
        themes.add(options[choice][1]);

        return themes;
    }

    private List<String> generateSuggestions(List<TarotCard> cards) {
        List<String> suggestions = new ArrayList<>();
        String[][] options = {
                {"首先，请对自己多一点耐心。",
                 "事情的发展需要时间，你也需要时间来处理这些能量。"},

                {"试着与自己的内心感受待在一起。",
                 "哪怕是不舒服的情绪，也请温柔地抱持它们。"},

                {"相信你的直觉，",
                 "它在以自己的方式引领你。"},

                {"有时候，放手比执着更需要勇气。",
                 "但请相信，结束是为了新的开始做准备。"},

                {"记得，无论发生什么，",
                 "你都是被爱着的，被支持着的。"}
        };

        int count = 2 + random.nextInt(2);
        for (int i = 0; i < count; i++) {
            int choice = (i + random.nextInt(options.length)) % options.length;
            suggestions.add(options[choice][0]);
            suggestions.add(options[choice][1]);
        }

        return suggestions;
    }

    private String getCardMeaningText(TarotCard card) {
        Map<String, String> meanings = CARD_MEANINGS.get(card.getId());
        if (meanings == null) {
            return "这张牌有独特的能量，想告诉你一些事情。";
        }
        String key = card.isUpright() ? "upright" : "reversed";
        return meanings.getOrDefault(key, "这张牌有其独特的讯息。");
    }

    private Flux<String> generateDemoChatResponse(String sessionId, String userMessage) {
        List<String> responses = new ArrayList<>();
        responses.add("亲爱的朋友，");
        responses.add("\n\n");
        responses.add("我听到你了。");
        responses.add("\n\n");

        String[] replies = {
                "我理解你的感受。",
                "这确实是一个值得好好思考的问题。",
                "谢谢你愿意与我分享这些。",
                "你能说这些，真的很勇敢。"
        };

        responses.add(replies[random.nextInt(replies.length)]);
        responses.add("\n\n");

        String[] followUps = {
                "其实很多时候，答案就在我们心里，",
                "只是我们需要一点时间来看见它。",
                "\n\n",
                "不要着急，",
                "事情会以它该有的方式展开的。"
        };

        for (String line : followUps) {
            responses.add(line);
        }

        responses.add("\n\n");
        responses.add("✨");

        return Flux.interval(Duration.ofMillis(30))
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

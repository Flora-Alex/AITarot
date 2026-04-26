package com.aitarot.service;

import com.aitarot.model.ChatMessage;
import com.aitarot.model.DivinationSession;
import com.aitarot.model.TarotCard;
import com.aitarot.model.dto.TarotReadingRequest;
import com.aitarot.prompt.PromptTemplates;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class TarotAiService {

    private final ChatClient chatClient;
    private final SessionService sessionService;
    
    @Value("${app.tarot.demo-mode:true}")
    private boolean demoMode;
    
    private final Random random = new Random();

    public Flux<String> chat(String sessionId, String userMessage) {
        DivinationSession session = sessionService.getSession(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }

        session.getConversationHistory().add(new ChatMessage("user", userMessage));
        
        // 演示模式
        if (demoMode || isApiKeyMissing()) {
            return generateDemoChatResponse(sessionId, userMessage);
        }

        try {
            String prompt = buildGuidancePrompt(session, userMessage);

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
        
        // 演示模式
        if (demoMode || isApiKeyMissing()) {
            List<TarotCard> cards = session.getSelectedCards();
            return generateDemoReading(session.getUserQuestion(), 
                    session.getSelectedSpread(), cards, sessionId);
        }

        try {
            String prompt = buildInterpretationPrompt(session);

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
    
    private Flux<String> generateDemoChatResponse(String sessionId, String userMessage) {
        List<String> responses = new ArrayList<>();
        responses.add("✨ ");
        responses.add("感谢你的分享。");
        responses.add("\n\n我理解你的感受。");
        
        String[] replies = {
            "保持内心的平静，",
            "相信一切都会好起来的。",
            "\n\n塔罗的智慧告诉你：",
            "每一次结束都是新的开始。"
        };
        
        for (String reply : replies) {
            responses.add(reply);
        }
        
        return Flux.interval(Duration.ofMillis(50))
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

    public Flux<String> doTarotReading(String sessionId, String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        // 检查是否是演示模式，或者API key未配置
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
    
    private boolean isApiKeyMissing() {
        return System.getenv("OPENAI_API_KEY") == null || 
               System.getenv("OPENAI_API_KEY").isEmpty() ||
               System.getenv("OPENAI_API_KEY").equals("your-api-key-here");
    }
    
    private Flux<String> generateDemoReading(String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards, String sessionId) {
        List<String> demoMessages = buildDemoMessages(question, spread, cards);
        
        Flux<String> demoFlux = Flux.interval(Duration.ofMillis(30))
                .take(demoMessages.size())
                .map(i -> demoMessages.get(i))
                .doOnComplete(() -> {
                    DivinationSession session = sessionService.getSession(sessionId);
                    if (session == null) return;
                    
                    StringBuilder fullResponse = new StringBuilder();
                    demoMessages.forEach(fullResponse::append);
                    session.getConversationHistory().add(new ChatMessage("assistant", fullResponse.toString()));
                    sessionService.saveSession(session);
                });
        
        return demoFlux;
    }
    
    private List<String> buildDemoMessages(String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        List<String> messages = new ArrayList<>();
        
        messages.add("🌙 ");
        messages.add("欢迎来到塔罗神秘屋...");
        messages.add("\n\n让我先看看你的牌面...\n");
        
        String spreadName = spread != null ? spread.getName() : "未知牌阵";
        messages.add("\n📜 你选择了【" + spreadName + "】进行占卜。\n\n");
        
        messages.add("✨ 现在为你解牌...\n\n");
        
        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            messages.add("【第" + (i + 1) + "张牌】");
            messages.add("👉 " + card.getNameCn());
            messages.add(" (" + (card.isUpright() ? "正位" : "逆位") + ")\n");
            
            String[] cardMeanings = getCardMeanings(card.getId(), card.isUpright());
            for (String meaning : cardMeanings) {
                messages.add(meaning);
            }
            messages.add("\n\n");
        }
        
        messages.add("🌟 综合解读：\n");
        messages.add("从牌面来看，");
        
        String[] interpretations = {
            "这是一个关于成长和转变的时期。",
            "你的直觉正在引导你走向正确的方向。",
            "需要保持耐心，相信过程。",
            "过去的经历正在为你带来宝贵的教训。",
            "新的机会正在向你招手。"
        };
        for (String interp : interpretations) {
            messages.add(interp);
        }
        
        messages.add("\n\n💫 建议：\n");
        messages.add("保持内心的平静，");
        messages.add("相信自己的力量，");
        messages.add("勇敢地向前走。");
        
        messages.add("\n\n🌟 祝福：");
        messages.add("\n愿塔罗之光指引你的道路，");
        messages.add("愿你找到内心的答案。");
        messages.add("\n\n✨ 如果你有任何问题，");
        messages.add("欢迎继续与我交流...");
        
        return messages;
    }
    
    private String[] getCardMeanings(String cardId, boolean upright) {
        String[][] meanings = {
            {"这张牌代表着新的开始。", "保持开放的心态迎接变化。"},
            {"显示出强大的创造力和行动力。", "你有能力实现自己的目标。"},
            {"直觉和内在智慧在指引着你。", "相信你的第六感。"},
            {"丰盛与母性的能量围绕着你。", "是时候去培养和创造了。"},
            {"领导力和结构感是关键。", "建立秩序，掌控局面。"}
        };
        
        int index = Math.abs(cardId.hashCode() % meanings.length);
        return meanings[index];
    }

    private String buildGuidancePrompt(DivinationSession session, String userMessage) {
        String coinResult = session.getCoinResult() != null 
                ? session.getCoinResult().getTheme() 
                : "未确定";
        
        return String.format(PromptTemplates.QUESTION_GUIDANCE, coinResult, userMessage);
    }

    private String buildInterpretationPrompt(DivinationSession session) {
        String coinResult = session.getCoinResult() != null 
                ? session.getCoinResult().getTheme() 
                : "未确定";
        
        String cards = session.getSelectedCards() != null 
                ? session.getSelectedCards().toString() 
                : "未抽牌";
        
        String question = session.getFinalQuestion() != null 
                ? session.getFinalQuestion() 
                : session.getUserQuestion();
        
        return String.format(PromptTemplates.TAROT_INTERPRETATION, coinResult, cards, question);
    }

    private String buildTarotReadingPrompt(String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        StringBuilder cardsInfo = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            TarotCard card = cards.get(i);
            cardsInfo.append(String.format("位置%d：%s(%s)，%s\n", 
                i + 1, card.getNameCn(), card.getName(), 
                card.isUpright() ? "正位" : "逆位"));
        }

        String spreadName = spread != null ? spread.getName() : "未知牌阵";

        return String.format(PromptTemplates.TAROT_READING, spreadName, cardsInfo.toString(), question);
    }
}

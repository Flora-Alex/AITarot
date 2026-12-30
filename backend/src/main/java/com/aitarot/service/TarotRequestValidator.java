package com.aitarot.service;

import com.aitarot.model.ChatMessage;
import com.aitarot.model.SpreadPositionMeanings;
import com.aitarot.model.TarotCard;
import com.aitarot.model.dto.ChatRequest;
import com.aitarot.model.dto.TarotReadingRequest;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 叫 AI 之前先查请求，不合格就抛 InvalidRequestException，里面是给用户看的说明
 */
public class TarotRequestValidator {

    private static final int MAX_QUESTION_CHARS = 200;
    private static final int MAX_OPTION_CHARS = 30;
    private static final int MAX_HISTORY_MESSAGES = 100;
    /** 之前的对话加上这次说的话 */
    private static final int MAX_CHAT_CHARS = 20000;

    public static class InvalidRequestException extends RuntimeException {
        public InvalidRequestException(String message) {
            super(message);
        }
    }

    public static void checkReading(TarotReadingRequest request) {
        require(StringUtils.hasText(request.getQuestion()), "还没有写问题，请先写下想问的事。");
        require(request.getQuestion().length() <= MAX_QUESTION_CHARS, "问题太长了，请控制在 " + MAX_QUESTION_CHARS + " 字以内。");

        String spreadId = request.getSpread() != null ? request.getSpread().getId() : null;
        require(StringUtils.hasText(spreadId), "还没有选牌阵，请先选一个牌阵。");
        require(SpreadPositionMeanings.hasSpreadDefinition(spreadId), "不认识这个牌阵，请重新选一个。");

        List<TarotCard> cards = request.getCards();
        require(cards != null && !cards.isEmpty(), "还没有抽牌，请先抽牌。");
        int cardCount = SpreadPositionMeanings.getCardCount(spreadId);
        require(cards.size() == cardCount, "牌的张数不对，这个牌阵要 " + cardCount + " 张，收到了 " + cards.size() + " 张。");
        for (TarotCard card : cards) {
            require(card != null && StringUtils.hasText(card.getNameCn()) && card.getUpright() != null,
                    "牌的信息不完整，每张牌都要有中文名和正逆位。");
        }

        if (SpreadPositionMeanings.TWO_CHOICE.equals(spreadId)) {
            require(StringUtils.hasText(request.getOptionA()) && StringUtils.hasText(request.getOptionB()),
                    "二选一要先写清选择 A 和选择 B。");
            require(request.getOptionA().length() <= MAX_OPTION_CHARS && request.getOptionB().length() <= MAX_OPTION_CHARS,
                    "选择 A 和选择 B 请各控制在 " + MAX_OPTION_CHARS + " 字以内。");
        }
    }

    public static void checkChat(ChatRequest request) {
        checkReading(request);
        require(StringUtils.hasText(request.getMessage()), "还没有写要追问的话。");

        List<ChatMessage> history = request.getHistory() != null ? request.getHistory() : List.of();
        require(history.size() <= MAX_HISTORY_MESSAGES, "这次聊得太久了，请开始新的占卜再继续问。");
        long chars = request.getMessage().length();
        for (ChatMessage message : history) {
            require(message != null && message.getContent() != null, "之前的对话记录不完整，请开始新的占卜。");
            chars += message.getContent().length();
        }
        require(chars <= MAX_CHAT_CHARS, "对话内容太长了，请写短一些，或者开始新的占卜再继续问。");
    }

    private static void require(boolean ok, String message) {
        if (!ok) {
            throw new InvalidRequestException(message);
        }
    }
}

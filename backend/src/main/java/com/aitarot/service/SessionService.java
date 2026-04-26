package com.aitarot.service;

import com.aitarot.model.CoinResult;
import com.aitarot.model.DivinationSession;
import com.aitarot.model.TarotCard;
import com.aitarot.model.dto.TarotReadingRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SessionService {

    private static final String SESSION_KEY_PREFIX = "tarot:session:";
    private static final long SESSION_TTL_HOURS = 24;

    private final RedisTemplate<String, Object> redisTemplate;

    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        DivinationSession session = new DivinationSession(sessionId);
        saveSession(session);
        return sessionId;
    }

    public DivinationSession getSession(String sessionId) {
        Object session = redisTemplate.opsForValue().get(SESSION_KEY_PREFIX + sessionId);
        if (session instanceof DivinationSession) {
            return (DivinationSession) session;
        }
        return null;
    }

    public CoinResult flipCoin(String sessionId) {
        DivinationSession session = getSession(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }
        
        CoinResult coinResult = CoinResult.random();
        session.setCoinResult(coinResult);
        saveSession(session);
        
        return coinResult;
    }

    public void selectCards(String sessionId, List<TarotCard> cards) {
        DivinationSession session = getSession(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }
        session.setSelectedCards(cards);
        saveSession(session);
    }

    public void saveReading(String sessionId, String question, TarotReadingRequest.SpreadInfo spread, List<TarotCard> cards) {
        DivinationSession session = getSession(sessionId);
        if (session == null) {
            session = new DivinationSession(sessionId);
        }
        session.setUserQuestion(question);
        session.setSelectedSpread(spread);
        session.setSelectedCards(cards);
        saveSession(session);
    }

    public void saveSession(DivinationSession session) {
        redisTemplate.opsForValue().set(SESSION_KEY_PREFIX + session.getSessionId(), 
                                         session, SESSION_TTL_HOURS, TimeUnit.HOURS);
    }
}

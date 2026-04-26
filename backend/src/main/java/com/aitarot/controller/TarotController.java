package com.aitarot.controller;

import com.aitarot.model.CoinResult;
import com.aitarot.model.dto.CardsSelectRequest;
import com.aitarot.model.dto.ChatRequest;
import com.aitarot.model.dto.CoinFlipRequest;
import com.aitarot.model.dto.TarotReadingRequest;
import com.aitarot.service.SessionService;
import com.aitarot.service.TarotAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/tarot")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TarotController {

    private final SessionService sessionService;
    private final TarotAiService tarotAiService;

    @PostMapping("/session")
    public String createSession() {
        return sessionService.createSession();
    }

    @PostMapping("/coin-flip")
    public CoinResult flipCoin(@RequestBody CoinFlipRequest request) {
        return sessionService.flipCoin(request.getSessionId());
    }

    @PostMapping("/cards")
    public void selectCards(@RequestBody CardsSelectRequest request) {
        sessionService.selectCards(request.getSessionId(), request.getCards());
    }

    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(@RequestBody ChatRequest request) {
        return tarotAiService.chat(request.getSessionId(), request.getMessage());
    }

    @PostMapping(value = "/interpret", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> interpret(@RequestParam String sessionId) {
        return tarotAiService.interpretTarot(sessionId);
    }

    @PostMapping(value = "/submit-reading", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> submitReading(@RequestBody TarotReadingRequest request) {
        sessionService.saveReading(request.getSessionId(), request.getQuestion(), request.getSpread(), request.getCards());
        return tarotAiService.doTarotReading(request.getSessionId(), request.getQuestion(), request.getSpread(), request.getCards());
    }
}

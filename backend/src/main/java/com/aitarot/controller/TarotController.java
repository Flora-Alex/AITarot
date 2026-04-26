package com.aitarot.controller;

import com.aitarot.model.dto.CardsSelectRequest;
import com.aitarot.model.dto.ChatRequest;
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

    @PostMapping("/cards")
    public void selectCards(@RequestBody CardsSelectRequest request) {
        sessionService.selectCards(request.getSessionId(), request.getCards());
    }

    @PostMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> chat(@RequestBody ChatRequest request) {
        Flux<String> response = tarotAiService.chat(request.getSessionId(), request.getMessage());
        return collectAndSave(response, request.getSessionId());
    }

    @PostMapping(value = "/interpret", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> interpret(@RequestParam String sessionId) {
        Flux<String> response = tarotAiService.interpretTarot(sessionId);
        return collectAndSave(response, sessionId);
    }

    @PostMapping(value = "/submit-reading", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> submitReading(@RequestBody TarotReadingRequest request) {
        sessionService.saveReading(request.getSessionId(), request.getQuestion(), request.getSpread(), request.getCards());
        Flux<String> response = tarotAiService.doTarotReading(request.getSessionId(), request.getQuestion(), request.getSpread(), request.getCards());
        return collectAndSave(response, request.getSessionId());
    }

    private Flux<String> collectAndSave(Flux<String> response, String sessionId) {
        StringBuilder fullResponse = new StringBuilder();
        return response.doOnNext(chunk -> fullResponse.append(chunk))
                .doOnComplete(() -> sessionService.addMessage(sessionId, "assistant", fullResponse.toString()));
    }
}

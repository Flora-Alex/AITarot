package com.aitarot.controller;

import com.aitarot.model.dto.ChatRequest;
import com.aitarot.model.dto.TarotReadingRequest;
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

    private final TarotAiService tarotAiService;

    @PostMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> chat(@RequestBody ChatRequest request) {
        return tarotAiService.chat(request.getQuestion(), request.getSpread(), request.getCards(),
                request.getHistory(), request.getMessage());
    }

    @PostMapping(value = "/submit-reading", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> submitReading(@RequestBody TarotReadingRequest request) {
        return tarotAiService.doTarotReading(request.getQuestion(), request.getSpread(), request.getCards());
    }
}

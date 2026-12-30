package com.aitarot.controller;

import com.aitarot.model.dto.ChatRequest;
import com.aitarot.model.dto.TarotReadingRequest;
import com.aitarot.service.TarotAiService;
import com.aitarot.service.TarotRequestValidator;
import com.aitarot.service.TarotRequestValidator.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;

@Slf4j
@RestController
@RequestMapping("/api/tarot")
@RequiredArgsConstructor
public class TarotController {

    private final TarotAiService tarotAiService;

    @PostMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> chat(@RequestBody ChatRequest request) {
        TarotRequestValidator.checkChat(request);
        return tarotAiService.chat(request);
    }

    @PostMapping(value = "/submit-reading", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> submitReading(@RequestBody TarotReadingRequest request) {
        TarotRequestValidator.checkReading(request);
        return tarotAiService.doTarotReading(request);
    }

    @ExceptionHandler
    public ResponseEntity<String> handleInvalid(InvalidRequestException e) {
        return badRequest(e.getMessage());
    }

    @ExceptionHandler
    public ResponseEntity<String> handleUnreadable(HttpMessageNotReadableException e) {
        return badRequest("请求的内容读不出来，请检查格式。");
    }

    private ResponseEntity<String> badRequest(String message) {
        log.info("请求不合格，没有调用 AI：{}", message);
        return ResponseEntity.badRequest()
                .contentType(new MediaType(MediaType.TEXT_PLAIN, StandardCharsets.UTF_8))
                .body(message);
    }
}

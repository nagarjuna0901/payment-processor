package com.lbg.payment.processor.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sample-publisher")
@RequiredArgsConstructor
@Slf4j
public class SamplePublisherController {

    private final KafkaSamplePublisher publisher;

    @GetMapping("/publish")
    public ResponseEntity<String> publishSample(@RequestParam(defaultValue = "20") int count) {
        log.info("Triggering publish of {} sample events", count);
        publisher.sendSampleEvents(count);
        return ResponseEntity.ok("Triggered publish of " + count + " events");
    }
}


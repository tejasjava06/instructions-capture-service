package com.example.instructions.controller;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.service.TradeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/upload")
    public ResponseEntity<List<CanonicalTrade>> upload(@RequestParam("file") MultipartFile file) {
        List<CanonicalTrade> processed = tradeService.processFile(file);
        return ResponseEntity.ok(processed);
    }

    @GetMapping("/trades")
    public Map<String, CanonicalTrade> trades() {
        return tradeService.getStoreSnapshot();
    }
}

package com.deutsch.progress;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping
    public ResponseEntity<List<CardProgress>> getProgress() {
        return ResponseEntity.ok(progressService.getProgress());
    }

    @GetMapping("/{cardId}")
    public ResponseEntity<CardProgress> getCardProgress(
            @PathVariable Long cardId
    ) {
        return ResponseEntity.ok(progressService.getCardProgress(cardId));
    }

    @PostMapping("/{cardId}/review")
    public ResponseEntity<CardProgress> reviewCard(
            @PathVariable Long cardId
    ) {
        return ResponseEntity.ok(progressService.reviewCard(cardId));
    }

    @PutMapping("/{cardId}/status")
    public ResponseEntity<CardProgress> updateStatus(
            @PathVariable Long cardId,
            @RequestParam CardProgress.ProgressStatus status
    ) {
        return ResponseEntity.ok(progressService.updateStatus(cardId, status));
    }
}
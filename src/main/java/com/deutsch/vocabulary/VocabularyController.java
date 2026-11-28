
package com.deutsch.vocabulary;

import com.deutsch.vocabulary.dto.VocabularyRequest;
import com.deutsch.vocabulary.dto.VocabularyResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
public class VocabularyController {

    private final VocabularyService vocabularyService;

    public VocabularyController(VocabularyService vocabularyService) {
        this.vocabularyService = vocabularyService;
    }

    // Get all vocabulary cards belonging to logged-in user
    @GetMapping
    public ResponseEntity<List<VocabularyResponse>> getAllCards() {

        return ResponseEntity.ok(
                vocabularyService.getAllCards()
        );
    }

    // Get a single vocabulary card
    @GetMapping("/{id}")
    public ResponseEntity<VocabularyResponse> getCardById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                vocabularyService.getCardById(id)
        );
    }

    // Add a new vocabulary card
    @PostMapping
    public ResponseEntity<VocabularyResponse> createCard(
            @Valid @RequestBody VocabularyRequest request) {

        VocabularyResponse response =
                vocabularyService.createCard(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Update an existing vocabulary card
    @PutMapping("/{id}")
    public ResponseEntity<VocabularyResponse> updateCard(
            @PathVariable Long id,
            @Valid @RequestBody VocabularyRequest request) {

        return ResponseEntity.ok(
                vocabularyService.updateCard(id, request)
        );
    }

    // Delete a vocabulary card
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(
            @PathVariable Long id) {

        vocabularyService.deleteCard(id);

        return ResponseEntity.noContent().build();
    }
}

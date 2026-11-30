
package com.deutsch.vocabulary;

import com.deutsch.vocabulary.dto.VocabularyRequest;
import com.deutsch.vocabulary.dto.VocabularyResponse;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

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

    // 1. Get all vocabulary cards
    @GetMapping
    public ResponseEntity<List<VocabularyResponse>> getAllCards() {

        return ResponseEntity.ok(
                vocabularyService.getAllCards()
        );
    }

    // 2. Get vocabulary card by ID
    @GetMapping("/{id}")
    public ResponseEntity<VocabularyResponse> getCardById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                vocabularyService.getCardById(id)
        );
    }

    // 3. Create new vocabulary card
    @PostMapping
    public ResponseEntity<VocabularyResponse> createCard(
            @Valid @RequestBody VocabularyRequest request) {

        VocabularyResponse response =
                vocabularyService.createCard(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // 4. Update vocabulary card
    @PutMapping("/{id}")
    public ResponseEntity<VocabularyResponse> updateCard(
            @PathVariable Long id,
            @Valid @RequestBody VocabularyRequest request) {

        return ResponseEntity.ok(
                vocabularyService.updateCard(id, request)
        );
    }

    // 5. Delete vocabulary card by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(
            @PathVariable Long id) {

        vocabularyService.deleteCard(id);

        return ResponseEntity.noContent().build();
    }

    // 6. Search vocabulary by German word
    @GetMapping("/search")
    public ResponseEntity<List<VocabularyResponse>> searchCards(
            @RequestParam String word) {

        return ResponseEntity.ok(
                vocabularyService.searchCards(word)
        );
    }

    // 7. Get vocabulary cards by difficulty
    @GetMapping("/difficulty/{level}")
    public ResponseEntity<List<VocabularyResponse>> getCardsByDifficulty(
            @PathVariable String level) {

        return ResponseEntity.ok(
                vocabularyService.getCardsByDifficulty(level)
        );
    }

    // 8. Get total vocabulary count
    @GetMapping("/count")
    public ResponseEntity<Long> getCardCount() {

        return ResponseEntity.ok(
                vocabularyService.getCardCount()
        );
    }

    // 9. Check whether a German word exists
    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkWordExists(
            @RequestParam String word) {

        return ResponseEntity.ok(
                vocabularyService.wordExists(word)
        );
    }

    // 10. Get random vocabulary card
    @GetMapping("/random")
    public ResponseEntity<VocabularyResponse> getRandomCard() {

        return ResponseEntity.ok(
                vocabularyService.getRandomCard()
        );
    }

    // 11. Delete all vocabulary cards
    @DeleteMapping
    public ResponseEntity<Void> deleteAllCards() {

        vocabularyService.deleteAllCards();

        return ResponseEntity.noContent().build();
    }

    // 12. Get paginated vocabulary cards
    @GetMapping("/page")
    public ResponseEntity<Page<VocabularyResponse>> getCardsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortBy).ascending()
        );

        return ResponseEntity.ok(
                vocabularyService.getCardsWithPagination(pageable)
        );
    }
}

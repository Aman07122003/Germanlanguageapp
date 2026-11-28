
package com.deutsch.vocabulary;

import com.deutsch.user.User;
import com.deutsch.vocabulary.dto.VocabularyRequest;
import com.deutsch.vocabulary.dto.VocabularyResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class VocabularyService {

    private final VocabularyRepository vocabularyRepository;

    public VocabularyService(VocabularyRepository vocabularyRepository) {
        this.vocabularyRepository = vocabularyRepository;
    }

    // Get all cards belonging to the logged-in user
    @Transactional(readOnly = true)
    public List<VocabularyResponse> getAllCards() {
        Long userId = getCurrentUserId();

        return vocabularyRepository.findAllByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get one card belonging to the logged-in user
    @Transactional(readOnly = true)
    public VocabularyResponse getCardById(Long id) {
        Long userId = getCurrentUserId();

        VocabularyCard card = findOwnedCard(id, userId);

        return toResponse(card);
    }

    // Create a new vocabulary card
    public VocabularyResponse createCard(VocabularyRequest request) {
        Long userId = getCurrentUserId();

        User user = new User();
        user.setId(userId);

        VocabularyCard card = new VocabularyCard();

        card.setUser(user);
        card.setWord(request.word());
        card.setWordType(request.wordType());
        card.setArticle(request.article());
        card.setTranslation(request.translation());
        card.setImageUrl(request.imageUrl());
        card.setGrammarData(request.grammarData());

        if (request.examples() != null) {
            card.setExamples(
                    request.examples().stream()
                            .map(example -> new VocabularyCard.Example(
                                    example.german(),
                                    example.english()
                            ))
                            .toList()
            );
        }

        VocabularyCard savedCard = vocabularyRepository.save(card);

        return toResponse(savedCard);
    }

    // Update an existing vocabulary card
    public VocabularyResponse updateCard(
            Long id,
            VocabularyRequest request
    ) {
        Long userId = getCurrentUserId();

        VocabularyCard card = findOwnedCard(id, userId);

        card.setWord(request.word());
        card.setWordType(request.wordType());
        card.setArticle(request.article());
        card.setTranslation(request.translation());
        card.setImageUrl(request.imageUrl());
        card.setGrammarData(request.grammarData());

        if (request.examples() != null) {
            card.setExamples(
                    request.examples().stream()
                            .map(example -> new VocabularyCard.Example(
                                    example.german(),
                                    example.english()
                            ))
                            .toList()
            );
        } else {
            card.setExamples(null);
        }

        return toResponse(vocabularyRepository.save(card));
    }

    // Delete a vocabulary card
    public void deleteCard(Long id) {
        Long userId = getCurrentUserId();

        VocabularyCard card = findOwnedCard(id, userId);

        vocabularyRepository.delete(card);
    }

    // Find a card only if it belongs to the current user
    private VocabularyCard findOwnedCard(Long id, Long userId) {
        return vocabularyRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vocabulary card not found"
                ));
    }

    // Convert entity into API response
    private VocabularyResponse toResponse(VocabularyCard card) {
        List<VocabularyResponse.Example> examples =
                card.getExamples() == null
                        ? List.of()
                        : card.getExamples().stream()
                          .map(example ->
                               new VocabularyResponse.Example(
                                       example.german(),
                                       example.english()
                               )
                          )
                          .toList();

        return new VocabularyResponse(
                card.getId(),
                card.getWord(),
                card.getWordType().name(),
                card.getArticle(),
                card.getTranslation(),
                card.getImageUrl(),
                card.getGrammarData(),
                examples,
                card.getCreatedAt()
        );
    }

    // Get authenticated user's database ID from JWT authentication
    private Long getCurrentUserId() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in first"
            );
        }

        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid authenticated user"
            );
        }
    }
}

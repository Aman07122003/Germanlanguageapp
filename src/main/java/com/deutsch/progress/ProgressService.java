package com.deutsch.progress;

import com.deutsch.user.User;
import com.deutsch.vocabulary.VocabularyCard;
import com.deutsch.vocabulary.VocabularyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ProgressService {

    private final ProgressRepository progressRepository;
    private final VocabularyRepository vocabularyRepository;

    public ProgressService(
            ProgressRepository progressRepository,
            VocabularyRepository vocabularyRepository
    ) {
        this.progressRepository = progressRepository;
        this.vocabularyRepository = vocabularyRepository;
    }

    @Transactional(readOnly = true)
    public List<CardProgress> getProgress() {
        return progressRepository.findAllByUserId(getCurrentUserId());
    }

    @Transactional(readOnly = true)
    public CardProgress getCardProgress(Long cardId) {
        return findProgress(cardId);
    }

    public CardProgress reviewCard(Long cardId) {
        Long userId = getCurrentUserId();
        CardProgress progress = progressRepository
                .findByUserIdAndCardId(userId, cardId)
                .orElseGet(() -> createProgress(userId, cardId));

        progress.setReviewCount(progress.getReviewCount() + 1);
        progress.setLastReviewedAt(LocalDateTime.now());
        progress.setStatus(resolveStatus(progress.getReviewCount()));
        progress.setNextReviewAt(LocalDateTime.now().plusHours(
                switch (progress.getStatus()) {
                    case NEW -> 24;
                    case LEARNING -> 48;
                    case REVIEW -> 72;
                    case MASTERED -> 168;
                }
        ));

        return progressRepository.save(progress);
    }

    public CardProgress updateStatus(Long cardId, CardProgress.ProgressStatus status) {
        Long userId = getCurrentUserId();
        CardProgress progress = progressRepository
                .findByUserIdAndCardId(userId, cardId)
                .orElseGet(() -> createProgress(userId, cardId));

        progress.setStatus(status);
        return progressRepository.save(progress);
    }

    private CardProgress createProgress(Long userId, Long cardId) {
        VocabularyCard card = vocabularyRepository.findByIdAndUserId(cardId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vocabulary card not found"
                ));

        User user = new User();
        user.setId(userId);

        return CardProgress.builder()
                .user(user)
                .card(card)
                .status(CardProgress.ProgressStatus.NEW)
                .reviewCount(0)
                .build();
    }

    private CardProgress findProgress(Long cardId) {
        Long userId = getCurrentUserId();
        return progressRepository.findByUserIdAndCardId(userId, cardId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Progress not found"
                ));
    }

    private CardProgress.ProgressStatus resolveStatus(int reviewCount) {
        if (reviewCount >= 10) {
            return CardProgress.ProgressStatus.MASTERED;
        }
        if (reviewCount >= 5) {
            return CardProgress.ProgressStatus.REVIEW;
        }
        if (reviewCount >= 2) {
            return CardProgress.ProgressStatus.LEARNING;
        }
        return CardProgress.ProgressStatus.NEW;
    }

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
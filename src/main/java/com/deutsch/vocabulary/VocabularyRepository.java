
package com.deutsch.vocabulary;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VocabularyRepository
        extends JpaRepository<VocabularyCard, Long> {

    // Get all cards belonging to a user
    List<VocabularyCard> findAllByUserId(Long userId);

    // Find a particular card belonging to a user
    Optional<VocabularyCard> findByIdAndUserId(
            Long id,
            Long userId
    );

    // Filter vocabulary by word type
    List<VocabularyCard> findAllByUserIdAndWordType(
            Long userId,
            VocabularyCard.WordType wordType
    );

    // Search vocabulary by German word
    List<VocabularyCard> findAllByUserIdAndWordContainingIgnoreCase(
            Long userId,
            String word
    );

    // Check whether a card belongs to a particular user
    boolean existsByIdAndUserId(Long id, Long userId);

    // Delete a card only if it belongs to the user
    void deleteByIdAndUserId(Long id, Long userId);

    Page<VocabularyCard> findAllByUserId(Long userId, Pageable pageable);

    long countByUserId(Long userId);

    boolean existsByUserIdAndWordIgnoreCase(Long userId, String word);

    void deleteAllByUserId(Long userId);
}

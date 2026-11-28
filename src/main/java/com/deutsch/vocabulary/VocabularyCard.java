
package com.deutsch.vocabulary;

import com.deutsch.user.User;
import jakarta.persistence.*;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(
        name = "vocabulary_cards",
        indexes = {
                @Index(name = "idx_cards_user", columnList = "user_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VocabularyCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // User who owns this vocabulary card
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // German word
    @Column(nullable = false, length = 150)
    private String word;

    // Word category
    @Enumerated(EnumType.STRING)
    @Column(name = "word_type", nullable = false, length = 30)
    private WordType wordType;

    // DER, DIE, DAS (only applicable to nouns)
    @Column(length = 10)
    private String article;

    // English meaning
    @Column(nullable = false, length = 255)
    private String translation;

    // Optional image URL
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // Grammar information
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "grammar_data", columnDefinition = "json")
    private Map<String, Object> grammarData;

    // Example sentences
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private List<Example> examples;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum WordType {
        NOUN,
        VERB,
        ADJECTIVE,
        ADVERB,
        OTHER
    }

    public record Example(
            String german,
            String english
    ) {}
}

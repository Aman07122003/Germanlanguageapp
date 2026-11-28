
package com.deutsch.vocabulary.dto;

public record VocabularyProgressResponse(

        Long cardId,
        String word,
        String translation,
        String status,
        int reviewCount

) {}

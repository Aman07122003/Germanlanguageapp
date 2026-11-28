
package com.deutsch.vocabulary.dto;

import com.deutsch.vocabulary.VocabularyCard;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

public record VocabularyRequest(

        @NotBlank(message = "Word is required")
        @Size(max = 150)
        String word,

        @NotNull(message = "Word type is required")
        VocabularyCard.WordType wordType,

        String article,

        @NotBlank(message = "Translation is required")
        @Size(max = 255)
        String translation,

        String imageUrl,

        Map<String, Object> grammarData,

        List<Example> examples

) {
    public record Example(String german, String english) {}
}

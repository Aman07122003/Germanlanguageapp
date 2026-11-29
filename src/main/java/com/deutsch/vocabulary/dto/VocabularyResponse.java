
package com.deutsch.vocabulary.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record VocabularyResponse(

        Long id,
        String word,
        String wordType,
        String article,
        String translation,
        String imageUrl,
        String name,
        Map<String, Object> grammarData,
        List<Example> examples,
        LocalDateTime createdAt

) {

    public record Example(
            String german,
            String english
    ) {}
}

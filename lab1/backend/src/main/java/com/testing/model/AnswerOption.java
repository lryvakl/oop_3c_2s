package com.testing.model;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AnswerOption {
    private Long id;
    private Long questionId;
    private String text;
    private boolean correct;
}

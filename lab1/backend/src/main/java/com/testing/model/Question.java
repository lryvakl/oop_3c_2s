package com.testing.model;

import lombok.*;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Question {
    private Long id;
    private Long testId;
    private String text;
    private boolean multi;
    private List<AnswerOption> options;
}

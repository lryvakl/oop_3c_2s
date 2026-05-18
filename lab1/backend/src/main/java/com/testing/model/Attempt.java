package com.testing.model;

import lombok.*;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Attempt {
    private Long id;
    private Long studentId;
    private Long testId;
    private int score;
    private int maxScore;
    private LocalDateTime finishedAt;
}

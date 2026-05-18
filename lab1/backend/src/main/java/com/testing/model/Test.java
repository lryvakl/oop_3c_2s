package com.testing.model;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Test {
    private Long id;
    private Long subjectId;
    private String title;
    private String description;
    private LocalDateTime createdAt;
    private List<Question> questions;
}

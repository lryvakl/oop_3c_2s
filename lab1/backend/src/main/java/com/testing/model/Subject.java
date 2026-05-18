package com.testing.model;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Subject {
    private Long id;
    private String name;
    private Long teacherId;
}

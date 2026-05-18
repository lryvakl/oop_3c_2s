package com.testing.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

public class Dtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LoginRequest { private String username; private String password; }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RegisterRequest {
        private String username;
        private String password;
        private String role; // TEACHER or STUDENT
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LoginResponse { private String token; private String role; private String username; }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SubjectDto { private Long id; private String name; private Long teacherId; }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TestSummaryDto {
        private Long id; private Long subjectId; private String title;
        private String description; private LocalDateTime createdAt;
        private Integer lastScore;        // null if not attempted by current user
        private Integer lastMaxScore;
        private LocalDateTime lastFinishedAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OptionDto { private Long id; private String text; private Boolean correct; }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class QuestionDto {
        private Long id; private String text; private boolean multi; private List<OptionDto> options;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TestDto {
        private Long id; private Long subjectId; private String title; private String description;
        private List<QuestionDto> questions;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AnswerSubmission { private Long questionId; private List<Long> optionIds; }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AttemptSubmission { private Long testId; private List<AnswerSubmission> answers; }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AttemptResult {
        private Long id; private Long testId; private int score; private int maxScore;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AttemptRowDto {
        private Long id; private String username;
        private int score; private int maxScore;
        private LocalDateTime finishedAt;
    }
}

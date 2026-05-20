package com.testing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class Dtos {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LoginRequest {
        @NotBlank private String username;
        @NotBlank private String password;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RegisterRequest {
        @NotBlank private String username;
        @NotBlank @Size(min = 4) private String password;
        @NotBlank private String role;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LoginResponse {
        private String token;
        private String role;
        private String username;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SubjectDto {
        private Long id;
        @NotBlank private String name;
        private Long teacherId;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TestSummaryDto {
        private Long id;
        private Long subjectId;
        private String title;
        private String description;
        private LocalDateTime createdAt;
        private Integer lastScore;
        private Integer lastMaxScore;
        private LocalDateTime lastFinishedAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OptionDto {
        private Long id;
        private String text;
        private Boolean correct;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class QuestionDto {
        private Long id;
        private String text;
        private boolean multi;
        private List<OptionDto> options;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TestDto {
        private Long id;
        @NotNull private Long subjectId;
        @NotBlank private String title;
        private String description;
        private List<QuestionDto> questions;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AnswerSubmission {
        private Long questionId;
        private List<Long> optionIds;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AttemptSubmission {
        @NotNull private Long testId;
        private List<AnswerSubmission> answers;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AttemptResult {
        private Long id;
        private Long testId;
        private int score;
        private int maxScore;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AttemptRowDto {
        private Long id;
        private String username;
        private int score;
        private int maxScore;
        private LocalDateTime finishedAt;
    }
}

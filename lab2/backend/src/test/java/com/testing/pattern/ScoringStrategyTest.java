package com.testing.pattern;

import com.testing.entity.AnswerOption;
import com.testing.entity.Question;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ScoringStrategyTest {

    private Question multiQuestion() {
        Question q = Question.builder().id(1L).multi(true).build();
        q.getOptions().add(AnswerOption.builder().id(1L).correct(true).build());
        q.getOptions().add(AnswerOption.builder().id(2L).correct(true).build());
        q.getOptions().add(AnswerOption.builder().id(3L).correct(false).build());
        return q;
    }

    private Question singleQuestion() {
        Question q = Question.builder().id(1L).multi(false).build();
        q.getOptions().add(AnswerOption.builder().id(10L).correct(true).build());
        q.getOptions().add(AnswerOption.builder().id(11L).correct(false).build());
        return q;
    }

    @Test
    void singleChoiceCorrect() {
        ScoringStrategy s = ScoringStrategy.forQuestion(singleQuestion());
        assertThat(s.score(singleQuestion(), List.of(10L))).isEqualTo(1);
    }

    @Test
    void singleChoiceWrong() {
        ScoringStrategy s = ScoringStrategy.forQuestion(singleQuestion());
        assertThat(s.score(singleQuestion(), List.of(11L))).isZero();
    }

    @Test
    void singleChoiceMultiplePicksReturnsZero() {
        ScoringStrategy s = ScoringStrategy.forQuestion(singleQuestion());
        assertThat(s.score(singleQuestion(), List.of(10L, 11L))).isZero();
    }

    @Test
    void multiChoiceExactMatch() {
        ScoringStrategy s = ScoringStrategy.forQuestion(multiQuestion());
        assertThat(s.score(multiQuestion(), List.of(1L, 2L))).isEqualTo(1);
    }

    @Test
    void multiChoicePartialZero() {
        ScoringStrategy s = ScoringStrategy.forQuestion(multiQuestion());
        assertThat(s.score(multiQuestion(), List.of(1L))).isZero();
    }

    @Test
    void multiChoiceExtraPickZero() {
        ScoringStrategy s = ScoringStrategy.forQuestion(multiQuestion());
        assertThat(s.score(multiQuestion(), List.of(1L, 2L, 3L))).isZero();
    }

    @Test
    void multiChoiceEmptyZero() {
        ScoringStrategy s = ScoringStrategy.forQuestion(multiQuestion());
        assertThat(s.score(multiQuestion(), List.of())).isZero();
    }
}

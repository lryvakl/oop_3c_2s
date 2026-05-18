package com.testing.pattern;

import com.testing.model.AnswerOption;
import com.testing.model.Question;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ScoringStrategyTest {

    private Question single() {
        return Question.builder().id(1L).multi(false).options(List.of(
                AnswerOption.builder().id(10L).correct(true).build(),
                AnswerOption.builder().id(11L).correct(false).build(),
                AnswerOption.builder().id(12L).correct(false).build()
        )).build();
    }

    private Question multi() {
        return Question.builder().id(2L).multi(true).options(List.of(
                AnswerOption.builder().id(20L).correct(true).build(),
                AnswerOption.builder().id(21L).correct(true).build(),
                AnswerOption.builder().id(22L).correct(false).build()
        )).build();
    }

    @Test
    void factoryReturnsCorrectStrategy() {
        assertThat(ScoringStrategy.forQuestion(single()))
                .isInstanceOf(ScoringStrategy.SingleChoiceScoring.class);
        assertThat(ScoringStrategy.forQuestion(multi()))
                .isInstanceOf(ScoringStrategy.MultiChoiceScoring.class);
    }

    @Test
    void singleChoice_correctPick_scoresOne() {
        Question q = single();
        assertThat(new ScoringStrategy.SingleChoiceScoring().score(q, List.of(10L))).isEqualTo(1);
    }

    @Test
    void singleChoice_wrongPick_scoresZero() {
        Question q = single();
        assertThat(new ScoringStrategy.SingleChoiceScoring().score(q, List.of(11L))).isEqualTo(0);
    }

    @Test
    void singleChoice_multiplePicks_scoresZero() {
        Question q = single();
        assertThat(new ScoringStrategy.SingleChoiceScoring().score(q, List.of(10L, 11L))).isEqualTo(0);
    }

    @Test
    void singleChoice_empty_scoresZero() {
        Question q = single();
        assertThat(new ScoringStrategy.SingleChoiceScoring().score(q, List.of())).isEqualTo(0);
        assertThat(new ScoringStrategy.SingleChoiceScoring().score(q, null)).isEqualTo(0);
    }

    @Test
    void multiChoice_exactlyCorrectSet_scoresOne() {
        Question q = multi();
        assertThat(new ScoringStrategy.MultiChoiceScoring().score(q, List.of(20L, 21L))).isEqualTo(1);
    }

    @Test
    void multiChoice_orderDoesNotMatter() {
        Question q = multi();
        assertThat(new ScoringStrategy.MultiChoiceScoring().score(q, List.of(21L, 20L))).isEqualTo(1);
    }

    @Test
    void multiChoice_partialCorrect_scoresZero() {
        Question q = multi();
        assertThat(new ScoringStrategy.MultiChoiceScoring().score(q, List.of(20L))).isEqualTo(0);
    }

    @Test
    void multiChoice_correctPlusIncorrect_scoresZero() {
        Question q = multi();
        assertThat(new ScoringStrategy.MultiChoiceScoring().score(q, List.of(20L, 21L, 22L))).isEqualTo(0);
    }

    @Test
    void multiChoice_empty_scoresZero() {
        Question q = multi();
        assertThat(new ScoringStrategy.MultiChoiceScoring().score(q, List.of())).isEqualTo(0);
        assertThat(new ScoringStrategy.MultiChoiceScoring().score(q, null)).isEqualTo(0);
    }
}

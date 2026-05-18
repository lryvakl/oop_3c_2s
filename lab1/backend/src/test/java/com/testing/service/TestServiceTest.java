package com.testing.service;

import com.testing.dao.AttemptDao;
import com.testing.dao.DaoFactory;
import com.testing.dao.TestDao;
import com.testing.dto.Dtos.AnswerSubmission;
import com.testing.dto.Dtos.AttemptSubmission;
import com.testing.model.AnswerOption;
import com.testing.model.Attempt;
import com.testing.model.Question;
import com.testing.model.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.MockedStatic;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TestServiceTest {

    private TestDao testDao;
    private AttemptDao attemptDao;
    private MockedStatic<DaoFactory> staticDao;
    private TestService svc;

    @BeforeEach
    void setUp() {
        testDao = mock(TestDao.class);
        attemptDao = mock(AttemptDao.class);
        staticDao = mockStatic(DaoFactory.class);
        staticDao.when(DaoFactory::tests).thenReturn(testDao);
        staticDao.when(DaoFactory::attempts).thenReturn(attemptDao);
        svc = new TestService();
    }

    @AfterEach
    void tearDown() { staticDao.close(); }

    private Test sampleTest() {
        return Test.builder()
                .id(1L).subjectId(1L).title("T").description("d")
                .questions(List.of(
                        Question.builder().id(10L).multi(false).options(List.of(
                                AnswerOption.builder().id(100L).correct(true).build(),
                                AnswerOption.builder().id(101L).correct(false).build()
                        )).build(),
                        Question.builder().id(11L).multi(true).options(List.of(
                                AnswerOption.builder().id(110L).correct(true).build(),
                                AnswerOption.builder().id(111L).correct(true).build(),
                                AnswerOption.builder().id(112L).correct(false).build()
                        )).build()
                ))
                .build();
    }

    @org.junit.jupiter.api.Test
    void grade_allCorrect_fullScore() {
        when(testDao.findFull(1L)).thenReturn(Optional.of(sampleTest()));
        when(attemptDao.save(any(Attempt.class))).thenAnswer(inv -> {
            Attempt a = inv.getArgument(0); a.setId(99L); return a;
        });

        var result = svc.grade(7L, AttemptSubmission.builder().testId(1L).answers(List.of(
                AnswerSubmission.builder().questionId(10L).optionIds(List.of(100L)).build(),
                AnswerSubmission.builder().questionId(11L).optionIds(List.of(110L, 111L)).build()
        )).build());

        assertThat(result.getScore()).isEqualTo(2);
        assertThat(result.getMaxScore()).isEqualTo(2);
        assertThat(result.getTestId()).isEqualTo(1L);
        verify(attemptDao).save(any(Attempt.class));
    }

    @org.junit.jupiter.api.Test
    void grade_partial_scoresOnlyCorrect() {
        when(testDao.findFull(1L)).thenReturn(Optional.of(sampleTest()));
        when(attemptDao.save(any(Attempt.class))).thenAnswer(inv -> {
            Attempt a = inv.getArgument(0); a.setId(1L); return a;
        });

        // single: wrong; multi: missing one
        var result = svc.grade(7L, AttemptSubmission.builder().testId(1L).answers(List.of(
                AnswerSubmission.builder().questionId(10L).optionIds(List.of(101L)).build(),
                AnswerSubmission.builder().questionId(11L).optionIds(List.of(110L)).build()
        )).build());

        assertThat(result.getScore()).isEqualTo(0);
        assertThat(result.getMaxScore()).isEqualTo(2);
    }

    @org.junit.jupiter.api.Test
    void grade_unknownTest_throws() {
        when(testDao.findFull(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> svc.grade(1L,
                AttemptSubmission.builder().testId(999L).answers(List.of()).build()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

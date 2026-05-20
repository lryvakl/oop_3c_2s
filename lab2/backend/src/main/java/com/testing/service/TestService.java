package com.testing.service;

import com.testing.dto.Dtos.*;
import com.testing.entity.*;
import com.testing.mapper.TestingMapper;
import com.testing.pattern.ScoringStrategy;
import com.testing.repository.AttemptRepository;
import com.testing.repository.SubjectRepository;
import com.testing.repository.TestRepository;
import com.testing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TestService {

    private final TestRepository tests;
    private final SubjectRepository subjects;
    private final UserRepository users;
    private final AttemptRepository attempts;
    private final TestingMapper mapper;

    @Transactional(readOnly = true)
    public List<TestSummaryDto> findAll() {
        return mapper.toSummaries(tests.findAll());
    }

    @Transactional(readOnly = true)
    public List<TestSummaryDto> findAllForStudent(long studentId) {
        List<TestSummaryDto> all = mapper.toSummaries(tests.findAll());
        Map<Long, Attempt> latest = attempts.findLatestForStudent(studentId).stream()
                .collect(Collectors.toMap(a -> a.getTest().getId(), a -> a, (a, b) -> a));
        for (TestSummaryDto s : all) {
            Attempt a = latest.get(s.getId());
            if (a != null) {
                s.setLastScore(a.getScore());
                s.setLastMaxScore(a.getMaxScore());
                s.setLastFinishedAt(a.getFinishedAt());
            }
        }
        return all;
    }

    @Transactional(readOnly = true)
    public TestDto findForStudent(long id) {
        Test t = tests.findFullById(id)
                .orElseThrow(() -> new IllegalArgumentException("test not found"));
        TestDto dto = mapper.toTestDto(t);
        if (dto.getQuestions() != null) {
            for (QuestionDto q : dto.getQuestions()) {
                if (q.getOptions() != null) q.getOptions().forEach(o -> o.setCorrect(null));
            }
        }
        return dto;
    }

    @Transactional
    public TestDto create(TestDto dto) {
        Subject subject = subjects.findById(dto.getSubjectId())
                .orElseThrow(() -> new IllegalArgumentException("subject not found"));

        Test t = Test.builder()
                .subject(subject)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .build();

        if (dto.getQuestions() != null) {
            for (QuestionDto qd : dto.getQuestions()) {
                Question q = Question.builder()
                        .test(t)
                        .text(qd.getText())
                        .multi(qd.isMulti())
                        .build();
                if (qd.getOptions() != null) {
                    for (OptionDto od : qd.getOptions()) {
                        q.getOptions().add(AnswerOption.builder()
                                .question(q)
                                .text(od.getText())
                                .correct(Boolean.TRUE.equals(od.getCorrect()))
                                .build());
                    }
                }
                t.getQuestions().add(q);
            }
        }

        Test saved = tests.save(t);
        return mapper.toTestDto(saved);
    }

    @Transactional(readOnly = true)
    public List<AttemptRowDto> attemptsFor(long testId) {
        return attempts.findByTestIdWithStudent(testId).stream()
                .map(a -> AttemptRowDto.builder()
                        .id(a.getId())
                        .username(a.getStudent().getUsername())
                        .score(a.getScore())
                        .maxScore(a.getMaxScore())
                        .finishedAt(a.getFinishedAt())
                        .build())
                .toList();
    }

    @Transactional
    public AttemptResult grade(long studentId, AttemptSubmission sub) {
        Test t = tests.findFullById(sub.getTestId())
                .orElseThrow(() -> new IllegalArgumentException("test not found"));
        User student = users.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("student not found"));

        Map<Long, List<Long>> picks = sub.getAnswers() == null ? Map.of() :
                sub.getAnswers().stream().collect(Collectors.toMap(
                        AnswerSubmission::getQuestionId,
                        a -> a.getOptionIds() == null ? List.of() : a.getOptionIds()
                ));

        int score = 0;
        int max = t.getQuestions().size();
        for (Question q : t.getQuestions()) {
            ScoringStrategy s = ScoringStrategy.forQuestion(q);
            score += s.score(q, picks.getOrDefault(q.getId(), List.of()));
        }

        Attempt saved = attempts.save(Attempt.builder()
                .student(student).test(t).score(score).maxScore(max).build());
        log.info("attempt saved id={} student={} test={} score={}/{}",
                saved.getId(), studentId, t.getId(), score, max);

        return AttemptResult.builder()
                .id(saved.getId()).testId(t.getId()).score(score).maxScore(max).build();
    }
}

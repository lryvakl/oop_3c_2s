package com.testing.pattern;

import com.testing.entity.AnswerOption;
import com.testing.entity.Question;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public interface ScoringStrategy {

    int score(Question q, List<Long> chosenOptionIds);

    static ScoringStrategy forQuestion(Question q) {
        return q.isMulti() ? new MultiChoiceScoring() : new SingleChoiceScoring();
    }

    class SingleChoiceScoring implements ScoringStrategy {
        @Override public int score(Question q, List<Long> chosen) {
            if (chosen == null || chosen.size() != 1) return 0;
            Long pick = chosen.get(0);
            return q.getOptions().stream()
                    .filter(AnswerOption::isCorrect)
                    .anyMatch(o -> o.getId().equals(pick)) ? 1 : 0;
        }
    }

    class MultiChoiceScoring implements ScoringStrategy {
        @Override public int score(Question q, List<Long> chosen) {
            Set<Long> correct = new HashSet<>();
            for (AnswerOption o : q.getOptions()) if (o.isCorrect()) correct.add(o.getId());
            Set<Long> picked = chosen == null ? Set.of() : new HashSet<>(chosen);
            return correct.equals(picked) ? 1 : 0;
        }
    }
}

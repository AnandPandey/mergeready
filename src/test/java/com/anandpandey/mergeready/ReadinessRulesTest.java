package com.anandpandey.mergeready;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class ReadinessRulesTest {

    private static PullRequest with(String... labels) {
        return new PullRequest(1, "title", "someone", false, List.of(labels));
    }

    @Test
    void readyWithWocsAndOneLevel() {
        assertEquals(List.of(), ReadinessRules.problems(with("wocs", "level 2", "bug")));
    }

    @Test
    void reportsEverythingThatIsMissing() {
        assertEquals(List.of("missing the wocs label", "missing a level label"),
                ReadinessRules.problems(with()));
    }

    @Test
    void rejectsTwoLevels() {
        assertEquals(List.of("has more than one level label"),
                ReadinessRules.problems(with("wocs", "level 1", "level 3")));
    }
}

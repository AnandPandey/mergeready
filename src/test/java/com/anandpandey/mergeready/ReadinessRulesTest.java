package com.anandpandey.mergeready;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class ReadinessRulesTest {

    private static PullRequest with(String... labels) {
        return new PullRequest(1, "title", "someone", false, List.of(labels), "Closes #1");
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
    
    @Test
    void reportsMissingIssueLink() {
        PullRequest pr = new PullRequest(1, "title", "someone", false,
              List.of("wocs", "level 1"), "Fixed a typo in the README");
        assertEquals(List.of("does not link an issue"), ReadinessRules.problems(pr));
    }
    
}

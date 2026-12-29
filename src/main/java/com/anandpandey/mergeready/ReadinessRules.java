package com.anandpandey.mergeready;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Decides what is still missing on a pull request. Plain Java, so it is easy to test. */
public final class ReadinessRules {

    private static final Set<String> LEVELS = Set.of("level 1", "level 2", "level 3");

    private ReadinessRules() {
    }

    /** An empty list means the labels are ready for merging. */
    public static List<String> problems(PullRequest pr) {
        List<String> problems = new ArrayList<>();
        if (!pr.labels().contains("wocs")) {
            problems.add("missing the wocs label");
        }
        long levels = pr.labels().stream().filter(LEVELS::contains).count();
        if (levels == 0) {
            problems.add("missing a level label");
        } else if (levels > 1) {
            problems.add("has more than one level label");
        }
        return problems;
    }
}

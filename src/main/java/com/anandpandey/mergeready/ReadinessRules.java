package com.anandpandey.mergeready;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Decides what is still missing on a pull request. Plain Java, so it is easy to test. */
public final class ReadinessRules {

    private static final Set<String> LEVELS = Set.of("level 1", "level 2", "level 3");
    private static final Pattern ISSUE_LINK = Pattern.compile(
        "(close[sd]?|fix(es|ed)?|resolve[sd]?|part of)\\s+#\\d+",
        Pattern.CASE_INSENSITIVE);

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
        if (pr.body() == null || !ISSUE_LINK.matcher(pr.body()).find()){
            problems.add("does not link an issue");
	}
        return problems;
    }
}

package com.anandpandey.mergeready;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Decides what is still missing on a pull request. Plain Java, so it is easy to test. */
public final class ReadinessRules {

    private static final Set<String> LEVELS = Set.of("level 1", "level 2", "level 3");
    private static final Pattern ISSUE_LINK = Pattern.compile(
        // The lookbehind stops words like "disclosed" or "prefix" from matching.
        "(?<![\\w-])(close[sd]?|fix(es|ed)?|resolve[sd]?|part of)\\s+#\\d+",
        Pattern.CASE_INSENSITIVE);
    // PR templates hide examples in HTML comments. An unclosed comment hides the rest of the text.
    private static final Pattern HTML_COMMENT = Pattern.compile("<!--.*?(-->|$)", Pattern.DOTALL);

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
        if (!linksAnIssue(pr.body())) {
            problems.add("does not link an issue");
        }
        return problems;
    }

    private static boolean linksAnIssue(String body) {
        if (body == null) {
            return false;
        }
        String visibleText = HTML_COMMENT.matcher(body).replaceAll(" ");
        return ISSUE_LINK.matcher(visibleText).find();
    }
}

package com.anandpandey.mergeready;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Decides what is still missing on a pull request. Plain Java, so it is easy to test. */
public final class ReadinessRules {

    private static final Pattern ISSUE_LINK = Pattern.compile(
        // The lookbehind stops words like "disclosed" or "prefix" from matching.
        "(?<![\\w-])(close[sd]?|fix(es|ed)?|resolve[sd]?|part of)\\s+#\\d+",
        Pattern.CASE_INSENSITIVE);
    // PR templates hide examples in HTML comments. An unclosed comment hides the rest of the text.
    private static final Pattern HTML_COMMENT = Pattern.compile("<!--.*?(-->|$)", Pattern.DOTALL);

    private final String requiredLabel;
    private final Set<String> levelLabels;

    public ReadinessRules(String requiredLabel, Set<String> levelLabels) {
        this.requiredLabel = requiredLabel;
        this.levelLabels = Set.copyOf(levelLabels);
    }

    /** An empty list means the labels are ready for merging. */
    public List<String> problems(PullRequest pr) {
        List<String> problems = new ArrayList<>();
        if (!pr.labels().contains(requiredLabel)) {
            problems.add("missing the " + requiredLabel + " label");
        }
        long levels = pr.labels().stream().filter(levelLabels::contains).count();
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

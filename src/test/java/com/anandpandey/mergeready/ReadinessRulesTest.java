package com.anandpandey.mergeready;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ReadinessRulesTest {

    private static final ReadinessRules RULES =
            new ReadinessRules("wocs", Set.of("level 1", "level 2", "level 3"));

    private static PullRequest with(String... labels) {
        return new PullRequest(1, "title", "someone", false, List.of(labels), "Closes #1");
    }

    @Test
    void readyWithWocsAndOneLevel() {
        assertEquals(List.of(), RULES.problems(with("wocs", "level 2", "bug")));
    }

    @Test
    void reportsEverythingThatIsMissing() {
        assertEquals(List.of("missing the wocs label", "missing a level label"),
                RULES.problems(with()));
    }

    @Test
    void rejectsTwoLevels() {
        assertEquals(List.of("has more than one level label"),
                RULES.problems(with("wocs", "level 1", "level 3")));
    }
    
    @Test
    void reportsMissingIssueLink() {
        PullRequest pr = new PullRequest(1, "title", "someone", false,
              List.of("wocs", "level 1"), "Fixed a typo in the README");
        assertEquals(List.of("does not link an issue"), RULES.problems(pr));
    }

    @Test
    void reportsMissingDescription() {
        PullRequest pr = new PullRequest(1, "title", "someone", false,
              List.of("wocs", "level 1"), null);
        assertEquals(List.of("does not link an issue"), RULES.problems(pr));
    }

    private static List<String> problemsFor(String body) {
        return RULES.problems(
                new PullRequest(1, "title", "someone", false, List.of("wocs", "level 1"), body));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Closes #1", "fixes #12", "Resolved #3", "Part of #6", "Done (closes #4)",
            "<!-- template hint -->\nCloses #5"
    })
    void acceptsRealIssueLinks(String body) {
        assertEquals(List.of(), problemsFor(body));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "This was disclosed #4", "prefix #2", "hot-fix #7",
            "<!-- Closes #123 -->", "<!--\nCloses #123\n-->\nMy change", "<!-- Closes #9"
    })
    void rejectsTextThatIsNotAnIssueLink(String body) {
        assertEquals(List.of("does not link an issue"), problemsFor(body));
    }

    @Test
    void namesTheConfiguredLabelWhenItIsMissing() {
        ReadinessRules rules = new ReadinessRules("gssoc", Set.of("easy", "hard"));
        PullRequest pr = new PullRequest(1, "title", "someone", false, List.of("easy"), "Closes #1");
        assertEquals(List.of("missing the gssoc label"), rules.problems(pr));
    }

    @Test
    void acceptsTheConfiguredLevelLabels() {
        ReadinessRules rules = new ReadinessRules("gssoc", Set.of("easy", "hard"));
        PullRequest pr = new PullRequest(1, "title", "someone", false, List.of("gssoc","hard"), "Closes #1");
        assertEquals(List.of(), rules.problems(pr));
    }

}

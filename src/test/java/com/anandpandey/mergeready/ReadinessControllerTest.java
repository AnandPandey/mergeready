package com.anandpandey.mergeready;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

class ReadinessControllerTest {

    @Test
    void answers429WhenGitHubLimitsTheRate() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("x-ratelimit-remaining", "0");
        GitHubClient limited = new GitHubClient("") {
            @Override
            public List<PullRequest> openPullRequests(String owner, String repo) {
                throw HttpClientErrorException.create(HttpStatus.FORBIDDEN, "Forbidden",
                        headers, new byte[0], StandardCharsets.UTF_8);
            }
        };

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new ReadinessController(limited, new ReadinessRules("wocs", Set.of("level 1")), true).readiness("someone", "repo"));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, error.getStatusCode());
    }

    @Test
    void labelledPullRequestWithRequestedChangesIsNotReady() {
        GitHubClient github = new GitHubClient("") {
            @Override
            public List<PullRequest> openPullRequests(String owner, String repo) {
                return List.of(new PullRequest(7, "title", "someone", false,
                        List.of("wocs", "level 1"), "Closes #1"));
            }

            @Override
            public List<Review> reviews(String owner, String repo, int number) {
                return List.of(new Review("asha", "CHANGES_REQUESTED"));
            }
        };
        ReadinessRules rules = new ReadinessRules("wocs", Set.of("level 1"));

        ReadinessController.Report report =
                new ReadinessController(github, rules, true).readiness("someone", "repo").get(0);

        assertEquals(List.of("changes requested by asha"), report.problems());
        assertEquals(false, report.ready());
    }

    @Test
    void labelledPullRequestWithoutAnApprovalIsNotReady() {
        GitHubClient github = new GitHubClient("") {
            @Override
            public List<PullRequest> openPullRequests(String owner, String repo) {
                return List.of(new PullRequest(7, "title", "someone", false,
                        List.of("wocs", "level 1"), "Closes #1"));
            }

            @Override
            public List<Review> reviews(String owner, String repo, int number) {
                return List.of();
            }
        };
        ReadinessRules rules = new ReadinessRules("wocs", Set.of("level 1"));

        ReadinessController.Report report =
                new ReadinessController(github, rules, true).readiness("someone", "repo").get(0);

        assertEquals(List.of("no approving review"), report.problems());
    }
}

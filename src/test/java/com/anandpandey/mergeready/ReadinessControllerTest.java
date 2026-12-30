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
                () -> new ReadinessController(limited, new ReadinessRules("wocs", Set.of("level 1"))).readiness("someone", "repo"));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, error.getStatusCode());
    }
}

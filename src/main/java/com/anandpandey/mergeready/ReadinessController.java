package com.anandpandey.mergeready;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ReadinessController {

    public record Report(int number, String title, String author, boolean ready, List<String> problems) {
    }

    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_.-]{1,100}");

    private final GitHubClient github;

    private final ReadinessRules rules;

    private final boolean requireApproval;

    public ReadinessController(GitHubClient github, ReadinessRules rules,
            @Value("${mergeready.require-approval}") boolean requireApproval) {
        this.requireApproval = requireApproval;
        this.github = github;
        this.rules = rules;
    }

    @GetMapping("/api/repos/{owner}/{repo}/readiness")
    public List<Report> readiness(@PathVariable String owner, @PathVariable String repo) {
        if (!NAME.matcher(owner).matches() || !NAME.matcher(repo).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid repository name");
        }
        try {
            return github.openPullRequests(owner, repo).stream()
                    .filter(pr -> !pr.draft())
                    .map(pr -> {
                        List<String> problems = new ArrayList<>(rules.problems(pr));
                        // Reviews cost one more request each, so read them only when the labels pass.
                        if (problems.isEmpty()) {
                            List<Review> reviews = github.reviews(owner, repo, pr.number());
                            Reviews.changesRequestedBy(reviews)
                                    .forEach(name -> problems.add("changes requested by " + name));
                            if (problems.isEmpty() && requireApproval && !Reviews.isApproved(reviews)) {
                                problems.add("no approving review");
                            }
                        }
                        return new Report(pr.number(), pr.title(), pr.author(), problems.isEmpty(), problems);
                    })
                    .toList();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "repository not found");
        } catch (HttpClientErrorException e) {
            if (isRateLimit(e)) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "GitHub's rate limit is reached. Wait a while, or set GITHUB_TOKEN and restart.");
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "GitHub refused the request");
        }
    }

    private static boolean isRateLimit(HttpClientErrorException e) {
        HttpHeaders headers = e.getResponseHeaders();
        return RateLimit.isReached(
                e.getStatusCode().value(),
                headers == null ? null : headers.getFirst("x-ratelimit-remaining"),
                headers == null ? null : headers.getFirst(HttpHeaders.RETRY_AFTER),
                e.getResponseBodyAsString());
    }
}

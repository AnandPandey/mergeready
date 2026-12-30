package com.anandpandey.mergeready;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Reads open pull requests from the GitHub REST API. */
@Component
public class GitHubClient {

    record Label(String name) {
    }

    record User(String login) {
    }

    record ReviewResponse(User user, String state) {
    }

    record PullResponse(@JsonProperty("number") int number, String title, User user,
                        boolean draft, List<Label> labels, String body) {
    }

    private static final int PAGE_SIZE = 100; // the most GitHub returns in one page
    private static final int MAX_PAGES = 10;

    private final RestClient http;

    public GitHubClient(@Value("${GITHUB_TOKEN:}") String token) {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json");
        // Without a token GitHub allows only 60 requests an hour.
        if (!token.isBlank()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        this.http = builder.build();
    }

    /** Returns up to 1000 open pull requests. */
    public List<PullRequest> openPullRequests(String owner, String repo) {
        return Pages.readAll(page -> onePage(owner, repo, page), PAGE_SIZE, MAX_PAGES).stream()
                .map(p -> new PullRequest(p.number(), p.title(), p.user().login(), p.draft(),
                        p.labels().stream().map(Label::name).toList(), p.body()))
                .toList();
    }

    /** Returns the reviews of one pull request, oldest first. */
    public List<Review> reviews(String owner, String repo, int number) {
        return Pages.readAll(page -> oneReviewPage(owner, repo, number, page), PAGE_SIZE, MAX_PAGES).stream()
                .filter(r -> r.user() != null) // the account was deleted
                .map(r -> new Review(r.user().login(), r.state()))
                .toList();
    }

    private List<ReviewResponse> oneReviewPage(String owner, String repo, int number, int page) {
        List<ReviewResponse> reviews = http.get()
                .uri("/repos/{owner}/{repo}/pulls/{number}/reviews?per_page={size}&page={page}",
                        owner, repo, number, PAGE_SIZE, page)
                .retrieve()
                .body(new ParameterizedTypeReference<List<ReviewResponse>>() { });
        return reviews == null ? List.of() : reviews;
    }

    private List<PullResponse> onePage(String owner, String repo, int page) {
        List<PullResponse> pulls = http.get()
                .uri("/repos/{owner}/{repo}/pulls?state=open&per_page={size}&page={page}",
                        owner, repo, PAGE_SIZE, page)
                .retrieve()
                .body(new ParameterizedTypeReference<List<PullResponse>>() { });
        return pulls == null ? List.of() : pulls;
    }
}

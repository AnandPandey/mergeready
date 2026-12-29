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

    record PullResponse(@JsonProperty("number") int number, String title, User user,
                        boolean draft, List<Label> labels, String body) {
    }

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

    /** Returns up to 100 open pull requests. Reading further pages is a later step. */
    public List<PullRequest> openPullRequests(String owner, String repo) {
        List<PullResponse> pulls = http.get()
                .uri("/repos/{owner}/{repo}/pulls?state=open&per_page=100", owner, repo)
                .retrieve()
                .body(new ParameterizedTypeReference<List<PullResponse>>() { });
        if (pulls == null) {
            return List.of();
        }
        return pulls.stream()
                .map(p -> new PullRequest(p.number(), p.title(), p.user().login(), p.draft(),
                        p.labels().stream().map(Label::name).toList(), p.body()))
                .toList();
    }
}

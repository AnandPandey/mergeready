# MergeReady

Lists the open pull requests of a GitHub repository that are not yet labelled for
Winter of Code Social (WOCS), so the labels can be added before merging.

A pull request passes when it has the `wocs` label, exactly one of
`level 1`, `level 2` or `level 3`, and a description that links an issue
(for example `Closes #12` or `Part of #6`).

## Run it

You need Java 17 or newer.

```bash
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```

Then open <http://localhost:8080> and type a repository as `owner/name`.

The same data is available as JSON:

```
http://localhost:8080/api/repos/{owner}/{repo}/readiness
```

Example response:

```json
[
  {
    "number": 64,
    "title": "Add glossary of terms used in project READMEs",
    "author": "Aditya-Rajput-00",
    "ready": false,
    "problems": ["missing the wocs label", "missing a level label"]
  }
]
```

Without a token GitHub allows 60 requests an hour. To raise the limit, set the
`GITHUB_TOKEN` environment variable. Never commit a token.

## How it is built

| File | Job |
| --- | --- |
| `ReadinessController` | the HTTP endpoint and error handling |
| `GitHubClient` | reads pull requests from the GitHub REST API |
| `ReadinessRules` | the label rules, in plain Java |

To use other labels, change `mergeready.required-label` and `mergeready.level-labels`
in `src/main/resources/application.properties`.

## Current limits

- `ready` covers labels, the issue link, requested changes and an approving review. It does not
  check CI results or merge conflicts, or whether an approval is older than the latest commit.
- Reviews are read only for pull requests that pass the other checks, one or more requests each.
- Draft pull requests are skipped.
- At most 1000 open pull requests are read (10 pages). Each page counts towards GitHub's rate limit.

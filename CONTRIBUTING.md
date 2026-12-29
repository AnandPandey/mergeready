# Contributing to MergeReady

Thank you for helping. Beginners are welcome.

## Pick an issue

1. Choose an open, unassigned issue and comment that you would like it.
2. Wait until it is assigned to you before starting.
3. Work on one issue at a time. If you stop, say so, and someone else can take it.

## Set up

You need Java 17 or newer and Git. Fork the repository, then:

```bash
git clone https://github.com/<your-username>/mergeready.git
cd mergeready
git switch -c short-name-for-your-change
./mvnw test                 # Windows: .\mvnw.cmd test
```

## Open a pull request

- Keep it to one issue and write `Closes #<number>` in the description.
- Add or update tests for behaviour you change.
- Run the tests and say what you ran.
- Never commit tokens or passwords.

## AI tools

You may use them. Say so in the pull request, read every line you submit and be
ready to explain it.

## Review

A maintainer reviews each pull request. Please be kind and patient.

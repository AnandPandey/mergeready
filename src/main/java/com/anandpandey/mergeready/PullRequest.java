package com.anandpandey.mergeready;

import java.util.List;

/** The few fields of a pull request that the rules need. */
public record PullRequest(int number, String title, String author, boolean draft, List<String> labels, String body) {
}

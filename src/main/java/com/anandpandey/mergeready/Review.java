package com.anandpandey.mergeready;

/** One review on a pull request. State is GitHub's value, such as APPROVED or CHANGES_REQUESTED. */
public record Review(String reviewer, String state) {
}

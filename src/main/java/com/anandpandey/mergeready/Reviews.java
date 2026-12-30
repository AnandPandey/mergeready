package com.anandpandey.mergeready;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Works out who is still asking for changes. Plain Java, so it is easy to test. */
public final class Reviews {

    private Reviews() {
    }

    /**
     * Takes reviews oldest first, as GitHub returns them. A later approval or dismissal by the same
     * reviewer clears the request. A comment changes nothing.
     */
    public static List<String> changesRequestedBy(List<Review> reviews) {
        Set<String> waiting = new LinkedHashSet<>();
        for (Review review : reviews) {
            switch (review.state()) {
                case "CHANGES_REQUESTED" -> waiting.add(review.reviewer());
                case "APPROVED", "DISMISSED" -> waiting.remove(review.reviewer());
                default -> { }
            }
        }
        return List.copyOf(waiting);
    }
}

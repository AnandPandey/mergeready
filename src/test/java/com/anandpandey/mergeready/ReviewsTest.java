package com.anandpandey.mergeready;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class ReviewsTest {

    @Test
    void reportsAReviewerWhoAskedForChanges() {
        List<Review> reviews = List.of(new Review("asha", "CHANGES_REQUESTED"));
        assertEquals(List.of("asha"), Reviews.changesRequestedBy(reviews));
    }

    @Test
    void laterApprovalBySameReviewerClearsIt() {
        List<Review> reviews = List.of(
                new Review("asha", "CHANGES_REQUESTED"), new Review("asha", "APPROVED"));
        assertEquals(List.of(), Reviews.changesRequestedBy(reviews));
    }

    @Test
    void commentAfterRequestedChangesDoesNotClearIt() {
        List<Review> reviews = List.of(
                new Review("asha", "CHANGES_REQUESTED"), new Review("asha", "COMMENTED"));
        assertEquals(List.of("asha"), Reviews.changesRequestedBy(reviews));
    }


    @Test
    void approvalByAnotherReviewerDoesNotClearIt() {
        List<Review> reviews = List.of(
                new Review("asha", "CHANGES_REQUESTED"), new Review("ravi", "APPROVED"));
        assertEquals(List.of("asha"), Reviews.changesRequestedBy(reviews));
    }
}

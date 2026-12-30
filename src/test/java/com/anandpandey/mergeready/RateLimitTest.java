package com.anandpandey.mergeready;

import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class RateLimitTest {

    @Test
    void status429IsARateLimit() {
        assertTrue(RateLimit.isReached(429, null, null, ""));
    }

    @Test
    void status403WithNothingRemainingIsARateLimit() {
        assertTrue(RateLimit.isReached(403, "0", null, ""));
    }

    @Test
    void ordinary403IsNotARateLimit() {
        assertFalse(RateLimit.isReached(403, "42", null, ""));
    }

    @Test
    void status403WithRetryAfterIsARateLimit() {
        assertTrue(RateLimit.isReached(403, "42", "60", ""));
    }
}

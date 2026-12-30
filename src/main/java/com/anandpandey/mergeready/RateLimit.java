package com.anandpandey.mergeready;

/** Tells a rate limit apart from other refusals by GitHub. Plain Java, so it is easy to test. */
public final class RateLimit {

    private RateLimit() {
    }

    /**
     * GitHub uses status 429, or 403 together with one of these signs: no requests remaining,
     * a Retry-After header, or a message that mentions the rate limit.
     */
    public static boolean isReached(int status, String remaining, String retryAfter, String body) {
        if (status == 429) {
            return true;
        }
        if (status != 403) {
            return false;
        }
        return "0".equals(remaining)
                || retryAfter != null
                || (body != null && body.toLowerCase().contains("rate limit"));
    }
}

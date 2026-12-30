package com.anandpandey.mergeready;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/** Collects the items of a paged API. Plain Java, so it is tested without calling GitHub. */
public final class Pages {

    private Pages() {
    }

    /**
     * Asks for page 1, 2, 3 and so on. A page with fewer than {@code pageSize} items is the last one.
     * Never asks for more than {@code maxPages} pages, so one large repository cannot use up the rate limit.
     */
    public static <T> List<T> readAll(IntFunction<List<T>> fetchPage, int pageSize, int maxPages) {
        List<T> all = new ArrayList<>();
        for (int page = 1; page <= maxPages; page++) {
            List<T> items = fetchPage.apply(page);
            all.addAll(items);
            if (items.size() < pageSize) {
                break;
            }
        }
        return all;
    }
}

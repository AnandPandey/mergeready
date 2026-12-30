package com.anandpandey.mergeready;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PagesTest {

    @Test
    void stopsAfterAShortPage() {
        List<Integer> asked = new ArrayList<>();
        List<String> items = Pages.readAll(page -> {
            asked.add(page);
            return page == 1 ? List.of("a", "b") : List.of("c");
        }, 2, 10);

        assertEquals(List.of("a", "b", "c"), items);
        assertEquals(List.of(1, 2), asked);
    }

    @Test
    void asksOnceMoreWhenTheLastPageIsFull() {
        List<Integer> asked = new ArrayList<>();
        List<String> items = Pages.readAll(page -> {
            asked.add(page);
            return page == 1 ? List.of("a", "b") : List.of();
        }, 2, 10);

        assertEquals(List.of("a", "b"), items);
        assertEquals(List.of(1, 2), asked);
    }
    
    @Test
    void stopsAtTheMaximumNumberOfPages() {
        List<Integer> asked = new ArrayList<>();
        List<String> items = Pages.readAll(page -> {
            asked.add(page);
            return List.of("a", "b");
        }, 2, 3);

        assertEquals(6, items.size());
        assertEquals(List.of(1,2,3), asked);
    }

}

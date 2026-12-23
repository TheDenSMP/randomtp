package net.developerden.randomtp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchAreaTest {
    private final SearchArea config = new SearchArea(-4300, 5100, -5450, 3950);

    @Test
    void smallBorderShrinksTheArea() {
        assertEquals(new SearchArea(-1432, 1536, -1577, 1391), config.within(52, -93, 1500, 1500));
    }

    @Test
    void largeBorderLeavesTheAreaAlone() {
        assertEquals(config, config.within(0, 0, 12500, 12500));
    }

    @Test
    void borderWinsWhenTheyDoNotOverlap() {
        assertEquals(new SearchArea(9916, 10084, -84, 84), config.within(10000, 0, 100, 100));
    }
}

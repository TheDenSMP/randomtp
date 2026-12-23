package net.developerden.randomtp;

import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoofedColumnTest {
    /** A column, bottom up: B bedrock, # solid, . air, ~ lava. */
    private static OptionalInt floor(String column) {
        return RoofedColumn.floorUnderRoof(column.length() - 1, 0,
                y -> at(column, y) == 'B', y -> at(column, y) == '#', y -> at(column, y) == '.');
    }

    private static char at(String column, int y) {
        return y < column.length() ? column.charAt(y) : '.';
    }

    @Test
    void landsOnTheCaveFloorNotTheRoof() {
        assertEquals(OptionalInt.of(2), floor("B##...##BB"));
    }

    @Test
    void ignoresBuildsOnTopOfTheRoof() {
        assertEquals(OptionalInt.of(2), floor("B##...##BB..#..."));
    }

    @Test
    void skipsLavaAndCrawlspaces() {
        assertEquals(OptionalInt.of(1), floor("B#..#~~#.#BB"));
    }

    @Test
    void solidColumnHasNoFloor() {
        assertEquals(OptionalInt.empty(), floor("B#####BB"));
    }
}

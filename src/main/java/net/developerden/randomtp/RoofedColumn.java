package net.developerden.randomtp;

import java.util.OptionalInt;
import java.util.function.IntPredicate;

/** For worlds with a bedrock ceiling, where the highest block is the roof. */
final class RoofedColumn {
    private RoofedColumn() {
    }

    /**
     * The highest floor under the roof with two passable blocks above it. Nothing counts
     * until the scan has passed through bedrock, so builds on top of the roof are ignored.
     */
    static OptionalInt floorUnderRoof(int top, int minY, IntPredicate isBedrock,
                                      IntPredicate canStandOn, IntPredicate isPassable) {
        boolean belowRoof = false;
        for (int y = top; y >= minY; y--) {
            if (isBedrock.test(y)) {
                belowRoof = true;
            } else if (belowRoof && canStandOn.test(y) && isPassable.test(y + 1) && isPassable.test(y + 2)) {
                return OptionalInt.of(y);
            }
        }
        return OptionalInt.empty();
    }
}

package net.developerden.randomtp.borders;

import org.bukkit.World;
import org.popcraft.chunkyborder.BorderData;
import org.popcraft.chunkyborder.ChunkyBorderProvider;

import java.util.Optional;

/** Only load this class when ChunkyBorder is installed. */
public final class ChunkyBorders {
    private ChunkyBorders() {
    }

    public static Optional<BorderData> of(World world) {
        // ChunkyBorder keys borders by namespaced world key, e.g. minecraft:the_nether
        return ChunkyBorderProvider.get().getBorder(world.getKey().toString());
    }
}

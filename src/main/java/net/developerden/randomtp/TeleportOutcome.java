package net.developerden.randomtp;

import org.bukkit.Location;

/** How a random teleport ended. Anything unexpected still fails the future instead. */
sealed interface TeleportOutcome {
    record Arrived(Location location) implements TeleportOutcome {
    }

    /** The player was already being teleported. */
    record Busy() implements TeleportOutcome {
    }

    /** No attempt found anywhere safe to land. */
    record NoSpot() implements TeleportOutcome {
    }

    /** The server or another plugin refused the teleport. */
    record Rejected() implements TeleportOutcome {
    }
}

package net.developerden.randomtp;

import net.developerden.randomtp.claims.ClaimProvider;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class Teleporter {
    private final Provider<RandomTPConfig> config;
    private final ClaimProvider claims;
    private final Set<UUID> teleporting = ConcurrentHashMap.newKeySet();

    @Inject
    public Teleporter(Provider<RandomTPConfig> config, ClaimProvider claims) {
        this.config = config;
        this.claims = claims;
    }

    public CompletableFuture<Location> teleport(@NotNull Player player) {
        if (teleporting.contains(player.getUniqueId())) {
            return CompletableFuture.failedFuture(new AlreadyTeleportingException());
        }
        teleporting.add(player.getUniqueId());
        // start inside the future so that a synchronous throw also reaches whenComplete
        return CompletableFuture.completedFuture(player.getWorld())
                .thenCompose(world -> findFreeLocation(world, 0))
                .thenCompose(location -> player.teleportAsync(location)
                        .thenApply(teleported -> {
                            if (!teleported) {
                                throw new TeleportRejectedException();
                            }
                            return location;
                        }))
                .whenComplete((location, error) -> teleporting.remove(player.getUniqueId()));
    }

    public boolean canTeleport(@NotNull Player player) {
        return !teleporting.contains(player.getUniqueId());
    }

    private CompletableFuture<Location> findFreeLocation(World world, int attempts) {
        if (attempts >= 50) {
            return CompletableFuture.failedFuture(new AllTeleportAttemptsFailedException());
        }
        final ThreadLocalRandom current = ThreadLocalRandom.current();
        final RandomTPConfig tpConfig = this.config.get();
        final int x = current.nextInt(tpConfig.minX(), tpConfig.maxX());
        final int z = current.nextInt(tpConfig.minZ(), tpConfig.maxZ());
        // never generate: an ungenerated chunk completes with null and counts as a failed attempt
        return world.getChunkAtAsync(x >> 4, z >> 4, false, true)
                .thenApply(c -> {
                    if (c == null) {
                        return null;
                    }
                    final var chunkSnapshot = c.getChunkSnapshot();
                    int y = chunkSnapshot.getHighestBlockYAt(x & 15, z & 15) - 1; // subtract 1
                    // so block checks and stuff work

                    final Material blockType = chunkSnapshot.getBlockType(x & 15, y, z & 15);
                    if (!blockType.isBlock() || blockType == Material.WATER || blockType == Material.LAVA) {
                        return null;
                    }
                    return new Location(world, x, y + 1.0, z);
                })
                .thenCompose(location -> {
                    if (location != null && !claims.isClaimed(location)) {
                        return CompletableFuture.completedFuture(location);
                    }
                    return findFreeLocation(world, attempts + 1);
                });

    }

    public static class AllTeleportAttemptsFailedException extends RuntimeException {
    }

    public static class TeleportRejectedException extends RuntimeException {
    }

    public static class AlreadyTeleportingException extends RuntimeException {

    }
}

package net.developerden.randomtp;

import net.developerden.randomtp.borders.ChunkyBorders;
import net.developerden.randomtp.claims.ClaimProvider;
import org.bukkit.Bukkit;
import org.bukkit.ChunkSnapshot;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.popcraft.chunkyborder.BorderData;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Optional;
import java.util.OptionalInt;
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
                .thenCompose(world -> {
                    final Optional<BorderData> border = Bukkit.getPluginManager().isPluginEnabled("ChunkyBorder")
                            ? ChunkyBorders.of(world)
                            : Optional.empty();
                    return findFreeLocation(world, border.orElse(null), 0);
                })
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

    private CompletableFuture<Location> findFreeLocation(World world, BorderData border, int attempts) {
        if (attempts >= 50) {
            return CompletableFuture.failedFuture(new AllTeleportAttemptsFailedException());
        }
        final ThreadLocalRandom current = ThreadLocalRandom.current();
        final RandomTPConfig tpConfig = this.config.get();
        SearchArea area = new SearchArea(tpConfig.minX(), tpConfig.maxX(), tpConfig.minZ(), tpConfig.maxZ());
        if (border != null) {
            area = area.within(border.getCenterX(), border.getCenterZ(), border.getRadiusX(), border.getRadiusZ());
        }
        final int x = current.nextInt(area.minX(), area.maxX());
        final int z = current.nextInt(area.minZ(), area.maxZ());
        // the area is the border's bounding box, which for a round border has corners outside it
        if (border != null && !border.getBorder().isBounding(x, z)) {
            return findFreeLocation(world, border, attempts + 1);
        }
        // never generate: an ungenerated chunk completes with null and counts as a failed attempt
        return world.getChunkAtAsync(x >> 4, z >> 4, false, true)
                .thenApply(c -> {
                    if (c == null) {
                        return null;
                    }
                    final ChunkSnapshot snapshot = c.getChunkSnapshot(true, true, false);
                    final int lx = x & 15, lz = z & 15;
                    // getHighestBlockYAt is the top non-air block itself (WORLD_SURFACE, so leaves count)
                    int top = snapshot.getHighestBlockYAt(lx, lz);
                    if (world.hasCeiling()) {
                        final OptionalInt under = RoofedColumn.floorUnderRoof(top, world.getMinHeight(),
                                y -> snapshot.getBlockType(lx, y, lz) == Material.BEDROCK,
                                y -> isSafeFloor(snapshot.getBlockType(lx, y, lz)),
                                y -> isPassable(snapshot.getBlockType(lx, y, lz)));
                        if (under.isEmpty()) {
                            return null;
                        }
                        top = under.getAsInt();
                    } else {
                        // land on the ground under trees rather than in the canopy
                        while (top > world.getMinHeight() && isTreeTop(snapshot.getBlockType(lx, top, lz))) {
                            top--;
                        }
                    }
                    final Material floor = snapshot.getBlockType(lx, top, lz);
                    final String biome = snapshot.getBiome(lx, top + 1, lz).getKey().getKey();
                    if (isBlocked(tpConfig.blockedBiomes(), biome) || isBlocked(tpConfig.blockedFloors(), floor.getKey().getKey())) {
                        return null;
                    }
                    if (!isSafeFloor(floor)
                            || top + 2 >= world.getMaxHeight()
                            || !isPassable(snapshot.getBlockType(lx, top + 1, lz))
                            || !isPassable(snapshot.getBlockType(lx, top + 2, lz))) {
                        return null;
                    }
                    return new Location(world, x + 0.5, top + 1.0, z + 0.5);
                })
                .thenCompose(location -> {
                    if (location != null && !claims.isClaimed(location)) {
                        return CompletableFuture.completedFuture(location);
                    }
                    return findFreeLocation(world, border, attempts + 1);
                });

    }

    private static boolean isBlocked(java.util.List<String> list, String key) {
        for (String entry : list) {
            final String e = entry.toLowerCase(java.util.Locale.ROOT);
            if (e.equals(key) || e.equals("minecraft:" + key)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTreeTop(Material type) {
        return Tag.LEAVES.isTagged(type) || Tag.LOGS.isTagged(type) || type.isAir()
                || type == Material.VINE || type == Material.MANGROVE_ROOTS || type == Material.BAMBOO;
    }

    static boolean isSafeFloor(Material type) {
        if (!type.isSolid() || Tag.LEAVES.isTagged(type)) {
            return false;
        }
        return switch (type) {
            case MAGMA_BLOCK, CACTUS, CAMPFIRE, SOUL_CAMPFIRE, POWDER_SNOW, POINTED_DRIPSTONE, SWEET_BERRY_BUSH -> false;
            default -> true;
        };
    }

    static boolean isPassable(Material type) {
        if (type.isAir()) {
            return true;
        }
        if (type.isSolid()) {
            return false;
        }
        return switch (type) {
            case WATER, LAVA, BUBBLE_COLUMN, POWDER_SNOW, FIRE, SOUL_FIRE, COBWEB, SWEET_BERRY_BUSH,
                 POINTED_DRIPSTONE, CAMPFIRE, SOUL_CAMPFIRE, NETHER_PORTAL, END_PORTAL, KELP, KELP_PLANT,
                 SEAGRASS, TALL_SEAGRASS -> false;
            default -> true;
        };
    }

    public static class AllTeleportAttemptsFailedException extends RuntimeException {
    }

    public static class TeleportRejectedException extends RuntimeException {
    }

    public static class AlreadyTeleportingException extends RuntimeException {

    }
}

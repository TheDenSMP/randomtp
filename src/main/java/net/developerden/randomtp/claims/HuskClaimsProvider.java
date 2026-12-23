package net.developerden.randomtp.claims;

import net.william278.huskclaims.api.BukkitHuskClaimsAPI;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public class HuskClaimsProvider implements ClaimProvider {
    private final BukkitHuskClaimsAPI api = BukkitHuskClaimsAPI.getInstance();

    @Override
    public boolean isClaimed(@NotNull Location location) {
        return api.isClaimAt(api.getPosition(location));
    }
}

package net.developerden.randomtp.claims;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import redempt.redclaims.claim.ClaimMap;

public class RedClaimsProvider implements ClaimProvider {
    @Override
    public boolean isClaimed(@NotNull Location location) {
        return ClaimMap.getClaim(location) != null;
    }
}

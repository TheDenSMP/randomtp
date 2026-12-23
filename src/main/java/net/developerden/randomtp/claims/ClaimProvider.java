package net.developerden.randomtp.claims;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

/**
 * Compatibility layer over claim plugins. To support another one, implement this
 * and register it in {@code HooksModule} and the softdepend list in plugin.yml.
 */
public interface ClaimProvider {
    boolean isClaimed(@NotNull Location location);
}

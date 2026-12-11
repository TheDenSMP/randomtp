package net.developerden.randomtp;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import net.developerden.randomtp.claims.ClaimProvider;
import net.developerden.randomtp.claims.HuskClaimsProvider;
import net.developerden.randomtp.claims.RedClaimsProvider;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;

import java.util.ArrayList;

public class HooksModule extends AbstractModule {
    @Provides
    public Economy getEconomy() {
        final var registration = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (registration == null) {
            throw new IllegalStateException("Economy plugin not found");
        }
        return registration.getProvider();
    }

    @Provides
    @Singleton
    public ClaimProvider getClaimProvider() {
        final var plugins = Bukkit.getPluginManager();
        final var providers = new ArrayList<ClaimProvider>();
        // getPlugin rather than isPluginEnabled: a claim plugin that failed to start
        // should break startup, not silently let players teleport into claims
        if (plugins.getPlugin("HuskClaims") != null) {
            providers.add(new HuskClaimsProvider());
        }
        if (plugins.getPlugin("RedClaims") != null) {
            providers.add(new RedClaimsProvider());
        }
        if (providers.isEmpty()) {
            Bukkit.getLogger().warning("[RandomTP] No supported claim plugin found, claims will not be avoided");
        }
        return location -> providers.stream().anyMatch(provider -> provider.isClaimed(location));
    }
}

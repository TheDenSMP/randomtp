package net.developerden.randomtp;

import me.bristermitten.mittenlib.collections.Maps;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.CompletionException;

public class RandomTPCommand implements TabExecutor {
    public static final String PLAYER = "{player}";
    private final Lang lang;
    private final Economy economy;
    private final Teleporter teleporter;
    private final Provider<RandomTPConfig> configProvider;

    @Inject
    public RandomTPCommand(Lang lang, Economy economy, Teleporter teleporter, Provider<RandomTPConfig> configProvider) {
        this.lang = lang;
        this.economy = economy;
        this.teleporter = teleporter;
        this.configProvider = configProvider;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        runCommand(sender, args);
        return true;
    }

    private void runCommand(@NotNull CommandSender sender, @NotNull String[] args) {
        final RandomTPRequest<Player> request = RandomTPRequest.parse(args,
                sender.hasPermission("devden.randomtp"),
                sender.hasPermission("devden.randomtp.other"),
                sender instanceof Player player ? Optional.of(player) : Optional.empty(),
                name -> Optional.ofNullable(Bukkit.getPlayer(name)));
        switch (request) {
            case RandomTPRequest.NoPermission<Player> ignored ->
                    lang.send(sender, RandomTPConfig.MessageConfig::noPermission);
            case RandomTPRequest.NotAPlayer<Player> ignored ->
                    lang.send(sender, RandomTPConfig.MessageConfig::notAPlayer);
            case RandomTPRequest.UnknownPlayer<Player> unknown ->
                    lang.send(sender, RandomTPConfig.MessageConfig::unknownPlayer, Maps.of(PLAYER, unknown.name()));
            case RandomTPRequest.Own<Player> own -> teleportPaying(own.player());
            case RandomTPRequest.Other<Player> other -> {
                if (!isBusy(other.target())) {
                    start(other.target(), OptionalInt.empty());
                }
            }
        }
    }

    private void teleportPaying(Player player) {
        if (isBusy(player)) {
            return;
        }
        final int cost = configProvider.get().tpCost();
        if (!economy.has(player, cost) || !economy.withdrawPlayer(player, cost).transactionSuccess()) {
            lang.send(player, RandomTPConfig.MessageConfig::tpFailedMoney, Maps.of(PLAYER, player.getName(), "{price}", cost));
            return;
        }
        start(player, OptionalInt.of(cost));
    }

    private boolean isBusy(Player target) {
        final boolean busy = !teleporter.canTeleport(target);
        if (busy) {
            lang.send(target, RandomTPConfig.MessageConfig::tpFailedAlreadyTeleporting, Maps.of(PLAYER, target.getName()));
        }
        return busy;
    }

    /** Teleports them, giving back what they paid if they end up going nowhere. */
    private void start(Player target, OptionalInt paid) {
        lang.send(target, RandomTPConfig.MessageConfig::tpStarting, Maps.of(PLAYER, target.getName()));
        teleporter.teleport(target)
                .whenComplete((outcome, error) -> {
                    if (error != null) {
                        getCause(error).printStackTrace(); // it's an actually serious error and we should log it
                        failed(target, paid);
                        return;
                    }
                    switch (outcome) {
                        case TeleportOutcome.Arrived arrived -> {
                            final var location = arrived.location();
                            lang.send(target, RandomTPConfig.MessageConfig::tpSuccess,
                                    Maps.of("{location}", location.getX() + ", " + location.getY() + ", " + location.getZ()));
                        }
                        case TeleportOutcome.Busy ignored -> {
                            failed(target, paid);
                            lang.send(target, RandomTPConfig.MessageConfig::tpFailedAlreadyTeleporting, Maps.of(PLAYER, target.getName()));
                        }
                        case TeleportOutcome.NoSpot ignored -> failed(target, paid);
                        case TeleportOutcome.Rejected ignored -> failed(target, paid);
                    }
                });
    }

    private void failed(Player target, OptionalInt paid) {
        lang.send(target, RandomTPConfig.MessageConfig::tpFailed, Maps.of(PLAYER, target.getName()));
        paid.ifPresent(cost -> economy.depositPlayer(target, cost));
    }

    private static Throwable getCause(Throwable error) {
        return error instanceof CompletionException ? error.getCause() : error;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (sender.hasPermission("devden.randomtp.other") && args.length == 0) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .toList();
        }
        return null;
    }
}

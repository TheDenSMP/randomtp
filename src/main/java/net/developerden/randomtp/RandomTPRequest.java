package net.developerden.randomtp;

import java.util.Optional;
import java.util.function.Function;

/**
 * What one {@code /randomtp} call asks for, decided before anything is charged or moved.
 *
 * @param <P> a player; a type parameter so this can be tested without a server
 */
sealed interface RandomTPRequest<P> {
    /** A player teleporting themselves, who pays. */
    record Own<P>(P player) implements RandomTPRequest<P> {
    }

    /** Console or an admin teleporting somebody, which is free. */
    record Other<P>(P target) implements RandomTPRequest<P> {
    }

    record NoPermission<P>() implements RandomTPRequest<P> {
    }

    record NotAPlayer<P>() implements RandomTPRequest<P> {
    }

    record UnknownPlayer<P>(String name) implements RandomTPRequest<P> {
    }

    static <P> RandomTPRequest<P> parse(String[] args, boolean mayUse, boolean mayUseOnOthers,
                                        Optional<P> self, Function<String, Optional<P>> findPlayer) {
        if (!mayUse || (args.length > 0 && !mayUseOnOthers)) {
            return new NoPermission<>();
        }
        if (args.length == 0) {
            return self.<RandomTPRequest<P>>map(Own::new).orElseGet(NotAPlayer::new);
        }
        return findPlayer.apply(args[0])
                .<RandomTPRequest<P>>map(Other::new)
                .orElseGet(() -> new UnknownPlayer<>(args[0]));
    }
}

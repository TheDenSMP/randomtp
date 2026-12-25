package net.developerden.randomtp;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RandomTPRequestTest {
    private static RandomTPRequest<String> parse(boolean mayUse, boolean others, Optional<String> self, String... args) {
        return RandomTPRequest.parse(args, mayUse, others, self,
                name -> name.equals("Sam") ? Optional.of(name) : Optional.empty());
    }

    @Test
    void playersTeleportThemselves() {
        assertEquals(new RandomTPRequest.Own<>("Alex"), parse(true, false, Optional.of("Alex")));
        assertEquals(new RandomTPRequest.NotAPlayer<String>(), parse(true, true, Optional.empty()));
    }

    @Test
    void teleportingSomeoneElseNeedsPermission() {
        assertEquals(new RandomTPRequest.NoPermission<String>(), parse(true, false, Optional.of("Alex"), "Sam"));
        assertEquals(new RandomTPRequest.NoPermission<String>(), parse(false, true, Optional.of("Alex")));
        assertEquals(new RandomTPRequest.Other<>("Sam"), parse(true, true, Optional.empty(), "Sam"));
        assertEquals(new RandomTPRequest.UnknownPlayer<String>("Kim"), parse(true, true, Optional.empty(), "Kim"));
    }
}

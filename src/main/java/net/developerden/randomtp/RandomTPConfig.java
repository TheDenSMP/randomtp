package net.developerden.randomtp;

import me.bristermitten.mittenlib.config.Config;
import me.bristermitten.mittenlib.config.Source;
import me.bristermitten.mittenlib.config.extension.UseObjectMapperSerialization;
import me.bristermitten.mittenlib.config.names.NamingPattern;
import me.bristermitten.mittenlib.config.names.NamingPatterns;
import me.bristermitten.mittenlib.lang.LangMessage;

import java.util.List;

@Config(requireDynamicInitialization = false)
@Source("config.yml")
@NamingPattern(NamingPatterns.LOWER_KEBAB_CASE)
public interface RandomTPConfig {
    int tpCost();

    int maxX();

    int minX();

    int maxZ();

    int minZ();

    /** Biome keys (e.g. "ocean", "minecraft:frozen_river") never landed in. */
    default List<String> blockedBiomes() {
        return List.of("ocean", "deep_ocean", "warm_ocean", "lukewarm_ocean", "deep_lukewarm_ocean", "cold_ocean",
                "deep_cold_ocean", "frozen_ocean", "deep_frozen_ocean", "river", "frozen_river", "beach",
                "snowy_beach", "stony_shore");
    }

    /** Materials never landed on. */
    default List<String> blockedFloors() {
        return List.of("ice", "packed_ice", "blue_ice", "frosted_ice");
    }

    MessageConfig messages();

    @Config
    interface MessageConfig {
        String prefix();

        @UseObjectMapperSerialization
        LangMessage notAPlayer();

        @UseObjectMapperSerialization
        LangMessage unknownPlayer();

        @UseObjectMapperSerialization
        LangMessage noPermission();

        @UseObjectMapperSerialization
        LangMessage tpStarting();

        @UseObjectMapperSerialization
        LangMessage tpSuccess();

        @UseObjectMapperSerialization
        LangMessage tpFailed();

        @UseObjectMapperSerialization
        LangMessage tpFailedMoney();

        @UseObjectMapperSerialization
        LangMessage tpFailedAlreadyTeleporting();
    }
}

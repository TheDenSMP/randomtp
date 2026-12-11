package net.developerden.randomtp;

import me.bristermitten.mittenlib.config.Config;
import me.bristermitten.mittenlib.config.Source;
import me.bristermitten.mittenlib.config.extension.UseObjectMapperSerialization;
import me.bristermitten.mittenlib.config.names.NamingPattern;
import me.bristermitten.mittenlib.config.names.NamingPatterns;
import me.bristermitten.mittenlib.lang.LangMessage;

@Config(requireDynamicInitialization = false)
@Source("config.yml")
@NamingPattern(NamingPatterns.LOWER_KEBAB_CASE)
public interface RandomTPConfig {
    int tpCost();

    int maxX();

    int minX();

    int maxZ();

    int minZ();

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

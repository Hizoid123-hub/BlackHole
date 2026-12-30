package net.hizoid123.blackhole.client.config.preset;

import me.fzzyhmstrs.fzzy_config.util.Translatable;

import java.util.Locale;

public enum Preset implements Translatable {
    DEFAULT,
    EMBER,
    ICE,
    VIOLET,
    EMERALD,
    CRIMSON,
    GOLD,
    ROSE,
    SUNSET,
    MONO,
    PIXEL,
    PERFORMANCE,
    CINEMATIC,
    MAXIMUM,
    SMOKE,
    VANILLA;

    private final String key = "blackhole.preset." + name().toLowerCase(Locale.ROOT);

    @Override
    public String translationKey() {
        return key;
    }

    @Override
    public String descriptionKey() {
        return key + ".desc";
    }
}

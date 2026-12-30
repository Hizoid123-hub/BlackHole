package net.hizoid123.blackhole.client.config.preset;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class BuiltInPresets {
    private static final Map<Preset, Map<String, Object>> VALUES = build();

    private BuiltInPresets() {}

    public static Map<String, Object> get(Preset preset) {
        return VALUES.getOrDefault(preset, Map.of());
    }

    private static Map<String, Object> p(String section, Object... kv) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(section + "." + kv[i], kv[i + 1]);
        }
        return m;
    }

    private static int[] rgb(int r, int g, int b) {
        return new int[]{r, g, b};
    }

    @SafeVarargs
    private static Map<String, Object> merge(Map<String, Object>... maps) {
        Map<String, Object> out = new HashMap<>();
        for (Map<String, Object> m : maps) {
            out.putAll(m);
        }
        return out;
    }

    private static Map<String, Object> palette(int hotR, int hotG, int hotB, int coolR, int coolG, int coolB,
                                               float brightness, float exposure, float glow,
                                               float speed, int glassR, int glassG, int glassB,
                                               int transparency, int matte, int gloss, int edgeGlow,
                                               int liquidStrength) {
        return merge(
                p("blackHole", "hotColor", rgb(hotR, hotG, hotB), "coolColor", rgb(coolR, coolG, coolB),
                        "diskBrightness", brightness, "exposure", exposure, "glow", glow, "speed", speed,
                        "smokeDisk", false, "smokeSmoothing", 40,
                        "pixelate", false, "posterize", false,
                        "pixelSize", 2, "pixelColors", 12, "pixelDither", 50),
                p("glass", "color", rgb(glassR, glassG, glassB), "transparency", transparency,
                        "matte", matte, "gloss", gloss, "roundness", 100,
                        "edgeGlow", edgeGlow, "edgeWidth", 100, "liquid", true, "liquidStrength", liquidStrength),
                p("animations", "enabled", true, "speed", 100,
                        "appear", true, "hover", true, "textReveal", true, "launchIntro", true),
                p("sound", "enabled", true, "ambient", false,
                        "hoverSoundId", "minecraft:block.amethyst_block.chime", "hoverPitch", 190, "hoverVolume", 100,
                        "clickSoundId", "minecraft:block.amethyst_cluster.hit", "clickPitch", 160, "clickVolume", 100)
        );
    }

    private static Map<Preset, Map<String, Object>> build() {
        Map<Preset, Map<String, Object>> m = new EnumMap<>(Preset.class);
        m.put(Preset.DEFAULT, Map.of());

        m.put(Preset.EMBER, palette(
                255, 92, 24, 255, 138, 60, 1.25f, 1.2f, 1.35f, 0.5f,
                172, 104, 48, 75, 99, 200, 200, 64));

        m.put(Preset.ICE, palette(
                215, 238, 255, 40, 90, 210, 1.3f, 1.6f, 1.4f, 0.4f,
                150, 225, 255, 45, 25, 140, 150, 130));

        m.put(Preset.VIOLET, palette(
                240, 215, 255, 120, 50, 200, 1.3f, 1.5f, 1.4f, 0.4f,
                170, 120, 255, 40, 40, 130, 150, 120));

        m.put(Preset.EMERALD, palette(
                210, 255, 225, 20, 150, 100, 1.2f, 1.4f, 1.2f, 0.4f,
                100, 230, 170, 40, 45, 120, 140, 110));

        m.put(Preset.CRIMSON, palette(
                255, 200, 190, 170, 20, 40, 1.4f, 1.4f, 1.1f, 0.45f,
                255, 110, 120, 40, 50, 120, 140, 110));

        m.put(Preset.GOLD, palette(
                255, 240, 170, 190, 120, 20, 1.3f, 1.4f, 1.2f, 0.4f,
                255, 190, 100, 45, 50, 130, 140, 110));

        m.put(Preset.ROSE, palette(
                255, 215, 245, 200, 40, 150, 1.3f, 1.4f, 1.3f, 0.4f,
                255, 130, 210, 40, 40, 130, 150, 115));

        m.put(Preset.SUNSET, palette(
                255, 210, 150, 120, 40, 140, 1.4f, 1.7f, 1.3f, 0.35f,
                255, 140, 120, 45, 40, 140, 160, 120));

        m.put(Preset.MONO, merge(
                palette(
                        240, 240, 240, 120, 120, 120, 1.0f, 1.3f, 0.6f, 0.35f,
                        190, 195, 205, 55, 100, 70, 90, 0),
                p("blackHole", "parallax", 15),
                p("glass", "roundness", 40, "liquid", false),
                p("animations", "textReveal", false)
        ));

        m.put(Preset.PIXEL, merge(
                p("blackHole", "quality", 3,
                        "smokeDisk", false, "pixelate", true, "posterize", true,
                        "pixelSize", 2, "pixelColors", 10, "pixelDither", 60,
                        "diskBrightness", 1.2f, "exposure", 1.4f, "glow", 1.0f, "speed", 0.4f,
                        "hotColor", rgb(255, 200, 120), "coolColor", rgb(150, 90, 200)),
                p("glass", "color", rgb(255, 190, 100), "transparency", 40, "matte", 35, "gloss", 110,
                        "roundness", 0, "edgeGlow", 130, "edgeWidth", 90, "liquid", false, "liquidStrength", 100),
                p("animations", "enabled", true, "speed", 100, "textReveal", false),
                p("sound", "enabled", true)
        ));

        m.put(Preset.PERFORMANCE, merge(
                p("blackHole", "quality", 1, "glow", 0.4f, "exposure", 1.3f, "diskBrightness", 1.0f, "parallax", 0,
                        "smokeDisk", false, "pixelate", false, "posterize", false,
                        "hotColor", rgb(255, 252, 245), "coolColor", rgb(92, 99, 112)),
                p("glass", "color", rgb(255, 255, 255), "transparency", 50, "matte", 70, "gloss", 80,
                        "roundness", 100, "edgeGlow", 100, "edgeWidth", 100, "liquid", false, "liquidStrength", 100),
                p("animations", "enabled", true, "speed", 100, "appear", false, "hover", true,
                        "textReveal", false, "launchIntro", false),
                p("sound", "enabled", true)
        ));

        m.put(Preset.CINEMATIC, merge(
                p("blackHole", "quality", 6, "exposure", 1.4f, "glow", 1.5f, "diskBrightness", 1.3f,
                        "speed", 0.35f, "parallax", 70,
                        "smokeDisk", false, "pixelate", false, "posterize", false,
                        "hotColor", rgb(255, 235, 205), "coolColor", rgb(80, 110, 190)),
                p("glass", "color", rgb(235, 240, 255), "transparency", 60, "matte", 40, "gloss", 170,
                        "roundness", 85, "edgeGlow", 170, "edgeWidth", 100, "liquid", true, "liquidStrength", 140),
                p("animations", "enabled", true, "speed", 140, "appear", true, "hover", true,
                        "textReveal", true, "launchIntro", true),
                p("sound", "enabled", true)
        ));

        m.put(Preset.MAXIMUM, merge(
                p("blackHole", "quality", 6, "exposure", 1.6f, "glow", 1.3f, "diskBrightness", 1.2f,
                        "smokeDisk", false, "pixelate", false, "posterize", false,
                        "hotColor", rgb(255, 252, 245), "coolColor", rgb(92, 99, 112)),
                p("glass", "color", rgb(255, 255, 255), "transparency", 50, "matte", 60, "gloss", 150,
                        "roundness", 100, "edgeGlow", 120, "edgeWidth", 100, "liquid", true, "liquidStrength", 130),
                p("animations", "enabled", true, "speed", 120, "appear", true, "hover", true,
                        "textReveal", true, "launchIntro", true),
                p("sound", "enabled", true)
        ));

        m.put(Preset.SMOKE, merge(
                palette(
                        255, 230, 200, 90, 80, 90, 1.25f, 1.25f, 1.3f, 0.3f,
                        200, 200, 205, 65, 70, 140, 110, 110),
                p("blackHole", "smokeDisk", true, "smokeSmoothing", 40),
                p("animations", "speed", 100)
        ));

        m.put(Preset.VANILLA, merge(
                p("blackHole", "enabled", false,
                        "smokeDisk", false, "pixelate", false, "posterize", false,
                        "hotColor", rgb(255, 252, 245), "coolColor", rgb(92, 99, 112),
                        "diskBrightness", 1.0f, "exposure", 1.58f, "glow", 1.0f, "speed", 0.4f, "parallax", 40),
                p("glass", "color", rgb(255, 255, 255), "transparency", 50, "matte", 60, "gloss", 100,
                        "roundness", 100, "edgeGlow", 100, "edgeWidth", 100,
                        "buttons", false, "sliders", false, "extraWidgets", false, "tooltips", false, "toasts", false,
                        "liquid", false, "liquidStrength", 100),
                p("animations", "enabled", false, "speed", 100, "appear", true, "hover", true,
                        "textReveal", true, "launchIntro", true),
                p("sound", "enabled", false, "ambient", false,
                        "hoverSoundId", "minecraft:block.amethyst_block.chime", "hoverPitch", 190, "hoverVolume", 100,
                        "clickSoundId", "minecraft:block.amethyst_cluster.hit", "clickPitch", 160, "clickVolume", 100)
        ));

        return m;
    }
}

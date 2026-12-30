package net.hizoid123.blackhole.client.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ConfigMigration {
    private static final Logger LOG = LoggerFactory.getLogger("blackhole");
    private static final Pattern GLOBAL = Pattern.compile("^(\\s*)global\\s*=\\s*(-?\\d+)\\s*(#.*)?$");
    private static final Pattern OBSOLETE = Pattern.compile("^\\s*(saveSlot|loadSlot|deleteSlot)\\s*=.*$");
    private static final Map<Integer, String> LEGACY_PRESETS = Map.ofEntries(
            Map.entry(0, "DEFAULT"),
            Map.entry(1, "EMBER"),
            Map.entry(2, "PERFORMANCE"),
            Map.entry(3, "CINEMATIC"),
            Map.entry(4, "MAXIMUM"),
            Map.entry(5, "MONO"),
            Map.entry(6, "PIXEL"),
            Map.entry(7, "VANILLA"),
            Map.entry(8, "VIOLET"),
            Map.entry(9, "EMERALD"),
            Map.entry(10, "CRIMSON"),
            Map.entry(11, "GOLD"),
            Map.entry(12, "ICE"),
            Map.entry(13, "ROSE"),
            Map.entry(14, "SUNSET")
    );

    private ConfigMigration() {}

    public static void migrate() {
        try {
            Path file = ModPaths.configDir().resolve("blackhole").resolve("config.toml");
            if (!Files.isRegularFile(file)) {
                return;
            }
            String text = Files.readString(file, StandardCharsets.UTF_8);
            String migrated = migrateText(text);
            if (!migrated.equals(text)) {
                Files.writeString(file, migrated, StandardCharsets.UTF_8);
                LOG.info("[blackhole] migrated legacy config {}", file);
            }
        } catch (Throwable t) {
            LOG.warn("[blackhole] could not migrate legacy config: {}", t.toString());
        }
    }

    static String migrateText(String text) {
        String[] lines = text.split("\\R", -1);
        List<String> out = new ArrayList<>(lines.length);
        boolean presets = false;
        boolean changed = false;
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                presets = trimmed.equals("[presets]");
                out.add(line);
                continue;
            }
            if (presets) {
                if (OBSOLETE.matcher(line).matches()) {
                    changed = true;
                    continue;
                }
                Matcher m = GLOBAL.matcher(line);
                if (m.matches()) {
                    int value;
                    try {
                        value = Integer.parseInt(m.group(2));
                    } catch (NumberFormatException e) {
                        value = 0;
                    }
                    String preset = LEGACY_PRESETS.getOrDefault(value, "DEFAULT");
                    out.add(m.group(1) + "global = \"" + preset + "\"" + (m.group(3) == null ? "" : " " + m.group(3)));
                    changed = true;
                    continue;
                }
            }
            out.add(line);
        }
        if (!changed) {
            return text;
        }
        return String.join("\n", out);
    }
}

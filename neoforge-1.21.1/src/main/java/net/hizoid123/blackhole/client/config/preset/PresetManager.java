package net.hizoid123.blackhole.client.config.preset;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;
import net.hizoid123.blackhole.client.config.BlackHoleConfig;
import net.hizoid123.blackhole.client.config.ModPaths;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class PresetManager {
    private static final Logger LOG = LoggerFactory.getLogger("blackhole");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String[] SECTIONS = {
            "blackHole", "glass", "animations", "sound"
    };
    private static final int MIN_SLOT = 1;
    private static final int MAX_SLOT = 10;
    private static final long CONFIRM_NANOS = 6_000_000_000L;
    private static final Set<String> PRESERVED = Set.of("sound.ambient", "sound.ambientVolume");
    private static final SystemToast.SystemToastId TOAST_ID = new SystemToast.SystemToastId(3200L);

    private record Setting(String key, Object field) {}

    private static BlackHoleConfig cfg;
    private static List<Setting> settings = List.of();
    private static Map<String, Object> defaults = Map.of();
    private static Map<String, Object> snapshot = Map.of();
    private static boolean ready = false;
    private static boolean failureLogged = false;
    private static Preset lastGlobal = Preset.DEFAULT;
    private static int pendingSaveSlot = 0;
    private static long pendingSaveAt = 0L;
    private static int pendingDeleteSlot = 0;
    private static long pendingDeleteAt = 0L;

    private PresetManager() {}

    public static void init(BlackHoleConfig config) {
        try {
            cfg = config;
            settings = collect(config);

            Map<String, Object> d = new HashMap<>();
            for (Setting s : collect(new BlackHoleConfig())) {
                d.put(s.key(), read(s.field()));
            }
            defaults = d;

            lastGlobal = cfg.presets.global.get();
            ready = !settings.isEmpty();
            if (ready) {
                snapshot = currentValues();
                LOG.info("[blackhole] presets ready: {} settings found", settings.size());
            } else {
                LOG.warn("[blackhole] presets disabled: no settings could be read from the config");
            }
        } catch (Throwable t) {
            LOG.warn("[blackhole] presets disabled: {}", t.toString());
        }
    }

    public static void tick() {
        if (!ready) {
            return;
        }
        try {
            Preset g = cfg.presets.global.get();
            if (g != lastGlobal) {
                lastGlobal = g;
                clearPending();
                applyGlobal(g);
            } else if (g != Preset.DEFAULT && differsFromSnapshot()) {
                cfg.presets.global.accept(Preset.DEFAULT);
                lastGlobal = Preset.DEFAULT;
                snapshot = currentValues();
                saveConfig();
                LOG.info("[blackhole] settings changed manually, preset switched to DEFAULT");
            }
        } catch (Throwable t) {
            if (!failureLogged) {
                failureLogged = true;
                LOG.warn("[blackhole] preset tick failed: {}", t.toString());
            }
        }
    }

    private static int currentSlot() {
        BlackHoleConfig config = cfg != null ? cfg : BlackHoleConfig.INSTANCE;
        return Math.min(Math.max(config.presets.slot.get(), MIN_SLOT), MAX_SLOT);
    }

    private static void clearPending() {
        pendingSaveSlot = 0;
        pendingSaveAt = 0L;
        pendingDeleteSlot = 0;
        pendingDeleteAt = 0L;
    }

    public static Component slotStatusText() {
        int slot = currentSlot();
        boolean exists = Files.isRegularFile(slotFile(slot));
        return Component.translatable(exists
                ? "blackhole.config.presets.slotStatus.occupied"
                : "blackhole.config.presets.slotStatus.empty", slot);
    }

    public static Component saveSlotText() {
        int slot = currentSlot();
        if (pendingSaveSlot == slot && System.nanoTime() - pendingSaveAt < CONFIRM_NANOS
                && Files.isRegularFile(slotFile(slot))) {
            return Component.translatable("blackhole.config.presets.saveSlot.confirm", slot);
        }
        return Component.translatable("blackhole.config.presets.saveSlot");
    }

    public static Component deleteSlotText() {
        int slot = currentSlot();
        if (pendingDeleteSlot == slot && System.nanoTime() - pendingDeleteAt < CONFIRM_NANOS
                && Files.isRegularFile(slotFile(slot))) {
            return Component.translatable("blackhole.config.presets.deleteSlot.confirm", slot);
        }
        return Component.translatable("blackhole.config.presets.deleteSlot");
    }

    private static boolean confirmSave(int slot) {
        long now = System.nanoTime();
        if (pendingSaveSlot == slot && now - pendingSaveAt < CONFIRM_NANOS) {
            clearPending();
            return true;
        }
        clearPending();
        pendingSaveSlot = slot;
        pendingSaveAt = now;
        return false;
    }

    private static boolean confirmDelete(int slot) {
        long now = System.nanoTime();
        if (pendingDeleteSlot == slot && now - pendingDeleteAt < CONFIRM_NANOS) {
            clearPending();
            return true;
        }
        clearPending();
        pendingDeleteSlot = slot;
        pendingDeleteAt = now;
        return false;
    }

    public static void applySelectedPreset() {
        if (!ready) {
            return;
        }
        clearPending();
        Preset preset = cfg.presets.global.get();
        lastGlobal = preset;
        applyGlobal(preset);
    }

    public static void saveCurrentSlot() {
        if (!ready) {
            return;
        }
        int slot = currentSlot();
        if (Files.isRegularFile(slotFile(slot)) && !confirmSave(slot)) {
            return;
        }
        clearPending();
        saveSlot(slot);
        toast(Component.translatable("blackhole.toast.slot.saved", slot));
    }

    public static void loadCurrentSlot() {
        if (!ready) {
            return;
        }
        clearPending();
        int slot = currentSlot();
        if (!Files.isRegularFile(slotFile(slot))) {
            LOG.info("[blackhole] slot {} is empty", slot);
            toast(Component.translatable("blackhole.toast.slot.empty", slot));
            return;
        }
        loadSlot(slot);
        toast(Component.translatable("blackhole.toast.slot.loaded", slot));
    }

    public static void deleteCurrentSlot() {
        if (!ready) {
            return;
        }
        int slot = currentSlot();
        if (!Files.isRegularFile(slotFile(slot))) {
            clearPending();
            toast(Component.translatable("blackhole.toast.slot.empty", slot));
            return;
        }
        if (!confirmDelete(slot)) {
            return;
        }
        boolean deleted = deleteSlot(slot);
        if (deleted) {
            toast(Component.translatable("blackhole.toast.slot.deleted", slot));
        } else {
            toast(Component.translatable("blackhole.toast.slot.empty", slot));
        }
    }

    private static Map<String, Object> currentValues() {
        Map<String, Object> values = new HashMap<>();
        for (Setting s : settings) {
            values.put(s.key(), read(s.field()));
        }
        return values;
    }

    private static boolean differsFromSnapshot() {
        for (Setting s : settings) {
            if (PRESERVED.contains(s.key())) {
                continue;
            }
            if (!same(snapshot.get(s.key()), read(s.field()))) {
                return true;
            }
        }
        return false;
    }

    private static void applyGlobal(Preset preset) {
        Map<String, Object> overrides = BuiltInPresets.get(preset);
        Map<String, Object> all = new HashMap<>();
        for (Setting s : settings) {
            Object value;
            if (PRESERVED.contains(s.key())) {
                boolean vanilla = preset == Preset.VANILLA && overrides.containsKey(s.key());
                value = vanilla ? overrides.get(s.key()) : read(s.field());
            } else {
                value = overrides.getOrDefault(s.key(), defaults.get(s.key()));
            }
            all.put(s.key(), value);
        }
        apply("preset " + preset.name().toLowerCase(), all);
        toast(Component.translatable("blackhole.toast.preset.applied", Component.translatable(preset.translationKey())));
    }

    private static Path slotFile(int slot) {
        int s = Math.min(Math.max(slot, MIN_SLOT), MAX_SLOT);
        return ModPaths.configDir().resolve("blackhole").resolve("presets")
                .resolve("slot" + s + ".json");
    }

    private static void saveSlot(int slot) {
        JsonObject values = new JsonObject();
        for (Setting s : settings) {
            Object v = read(s.field());
            if (v != null) {
                values.add(s.key(), toJson(v));
            }
        }
        JsonObject root = new JsonObject();
        root.addProperty("slot", slot);
        root.add("settings", values);

        Path file = slotFile(slot);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
            LOG.info("[blackhole] saved {} settings to slot {} ({})", values.size(), slot, file);
        } catch (IOException e) {
            LOG.warn("[blackhole] could not save slot {}: {}", slot, e.toString());
        }
    }

    private static void loadSlot(int slot) {
        Path file = slotFile(slot);
        if (!Files.isRegularFile(file)) {
            LOG.info("[blackhole] slot {} is empty", slot);
            return;
        }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject values = root.getAsJsonObject("settings");
            if (values == null) {
                LOG.warn("[blackhole] slot {} has no settings", slot);
                return;
            }
            Map<String, Object> map = new HashMap<>();
            for (Setting s : settings) {
                if (values.has(s.key())) {
                    Object v = fromJson(values.get(s.key()));
                    if (v != null) {
                        map.put(s.key(), v);
                    }
                }
            }
            apply("slot " + slot, map);
        } catch (Throwable t) {
            LOG.warn("[blackhole] could not load slot {}: {}", slot, t.toString());
        }
    }

    private static boolean deleteSlot(int slot) {
        try {
            boolean deleted = Files.deleteIfExists(slotFile(slot));
            LOG.info("[blackhole] slot {} {}", slot, deleted ? "deleted" : "was already empty");
            return deleted;
        } catch (IOException e) {
            LOG.warn("[blackhole] could not delete slot {}: {}", slot, e.toString());
            return false;
        }
    }

    private static void apply(String label, Map<String, Object> values) {
        List<String> changes = new ArrayList<>();
        for (Setting s : settings) {
            Object target = values.get(s.key());
            if (target == null) {
                continue;
            }
            Object before = read(s.field());
            if (!write(s.field(), target)) {
                LOG.warn("[blackhole] could not set {} to {}", s.key(), show(target));
                continue;
            }
            Object after = read(s.field());
            if (!same(before, after)) {
                changes.add(s.key() + ": " + show(before) + " -> " + show(after));
            }
        }
        snapshot = currentValues();
        saveConfig();
        LOG.info("[blackhole] {} applied, {} setting(s) changed", label, changes.size());
        for (String c : changes) {
            LOG.info("[blackhole]   {}", c);
        }
    }

    private static void toast(Component message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gui == null || mc.getToasts() == null) {
            return;
        }
        SystemToast.add(mc.getToasts(), TOAST_ID, Component.translatable("blackhole.toast.title"), message);
    }

    private static void saveConfig() {
        try {
            cfg.getClass().getMethod("save").invoke(cfg);
        } catch (Throwable t) {
            LOG.warn("[blackhole] could not save the config file: {}", t.toString());
        }
    }

    private static List<Setting> collect(BlackHoleConfig config) throws IllegalAccessException {
        List<Setting> out = new ArrayList<>();
        for (String sectionName : SECTIONS) {
            Object section;
            try {
                section = BlackHoleConfig.class.getField(sectionName).get(config);
            } catch (NoSuchFieldException e) {
                continue;
            }
            for (Field f : section.getClass().getFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                Object field = f.get(section);
                if (field != null && hasMethod(field, "get", 0) && hasMethod(field, "accept", 1)) {
                    out.add(new Setting(sectionName + "." + f.getName(), field));
                }
            }
        }
        return out;
    }

    private static boolean hasMethod(Object o, String name, int params) {
        for (Method m : o.getClass().getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == params) {
                return true;
            }
        }
        return false;
    }

    private static Object readRaw(Object field) throws Exception {
        for (Method m : field.getClass().getMethods()) {
            if (m.getName().equals("getUnconditional") && m.getParameterCount() == 0) {
                m.setAccessible(true);
                return m.invoke(field);
            }
        }
        return field.getClass().getMethod("get").invoke(field);
    }

    private static Object read(Object field) {
        try {
            return normalize(readRaw(field));
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean write(Object field, Object value) {
        try {
            Object current = readRaw(field);
            Object converted = convert(value, current);
            if (converted == null) {
                return false;
            }
            for (Method m : field.getClass().getMethods()) {
                if (!m.getName().equals("accept") || m.getParameterCount() != 1) {
                    continue;
                }
                if (!box(m.getParameterTypes()[0]).isInstance(converted)) {
                    continue;
                }
                m.setAccessible(true);
                m.invoke(field, converted);
                return true;
            }
        } catch (Throwable t) {
            LOG.warn("[blackhole] write failed: {}", t.toString());
        }
        return false;
    }

    private static Class<?> box(Class<?> c) {
        if (!c.isPrimitive()) return c;
        if (c == int.class) return Integer.class;
        if (c == float.class) return Float.class;
        if (c == double.class) return Double.class;
        if (c == boolean.class) return Boolean.class;
        if (c == long.class) return Long.class;
        return c;
    }

    private static Object normalize(Object v) {
        if (v == null) return null;
        if (v instanceof Boolean || v instanceof String) return v;
        if (v instanceof Integer || v instanceof Long || v instanceof Short || v instanceof Byte) {
            return ((Number) v).intValue();
        }
        if (v instanceof Number n) return n.floatValue();
        if (v instanceof ResourceLocation) return v.toString();
        int[] rgb = colorOf(v);
        return rgb != null ? rgb : v.toString();
    }

    private static int[] colorOf(Object v) {
        try {
            Class<?> c = v.getClass();
            return new int[]{
                    ((Number) c.getMethod("getR").invoke(v)).intValue(),
                    ((Number) c.getMethod("getG").invoke(v)).intValue(),
                    ((Number) c.getMethod("getB").invoke(v)).intValue()};
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object convert(Object value, Object current) {
        if (current instanceof Boolean) {
            if (value instanceof Boolean) return value;
            return value instanceof Number n ? Boolean.valueOf(n.intValue() != 0) : null;
        }
        if (current instanceof Integer) return value instanceof Number n ? (Object) n.intValue() : null;
        if (current instanceof Float) return value instanceof Number n ? (Object) n.floatValue() : null;
        if (current instanceof Double) return value instanceof Number n ? (Object) n.doubleValue() : null;
        if (current instanceof String) return value == null ? null : value.toString();
        if (current instanceof ResourceLocation) return value == null ? null : parseId(value.toString());
        if (value instanceof int[] rgb && rgb.length >= 3 && colorOf(current) != null) return makeColor(rgb);
        return null;
    }

    private static Object makeColor(int[] rgb) {
        return new ValidatedColor(channel(rgb[0]), channel(rgb[1]), channel(rgb[2])).get();
    }

    private static int channel(int v) {
        return Math.min(Math.max(v, 0), 255);
    }

    private static ResourceLocation parseId(String s) {
        int i = s.indexOf(':');
        return i < 0
                ? ResourceLocation.fromNamespaceAndPath("minecraft", s)
                : ResourceLocation.fromNamespaceAndPath(s.substring(0, i), s.substring(i + 1));
    }

    private static boolean same(Object a, Object b) {
        if (a instanceof int[] x && b instanceof int[] y) return Arrays.equals(x, y);
        return Objects.equals(a, b);
    }

    private static String show(Object v) {
        if (v instanceof int[] c && c.length >= 3) return String.format("#%02X%02X%02X", c[0], c[1], c[2]);
        return String.valueOf(v);
    }

    private static JsonElement toJson(Object v) {
        if (v instanceof Boolean b) return new JsonPrimitive(b);
        if (v instanceof Number n) return new JsonPrimitive(n);
        if (v instanceof int[] a) {
            JsonArray arr = new JsonArray();
            for (int x : a) arr.add(x);
            return arr;
        }
        return new JsonPrimitive(String.valueOf(v));
    }

    private static Object fromJson(JsonElement e) {
        if (e.isJsonArray()) {
            JsonArray a = e.getAsJsonArray();
            return a.size() >= 3
                    ? new int[]{a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt()}
                    : null;
        }
        if (e.isJsonPrimitive()) {
            JsonPrimitive p = e.getAsJsonPrimitive();
            if (p.isBoolean()) return p.getAsBoolean();
            if (p.isNumber()) return p.getAsNumber();
            return p.getAsString();
        }
        return null;
    }
}

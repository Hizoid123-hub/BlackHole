package net.hizoid123.blackhole.client.config;

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigAction;
import me.fzzyhmstrs.fzzy_config.config.ConfigGroup;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedCondition;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum;
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import net.hizoid123.blackhole.client.config.preset.Preset;
import net.hizoid123.blackhole.client.config.preset.PresetManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class BlackHoleConfig extends Config {
    static {
        ConfigMigration.migrate();
    }

    public static final BlackHoleConfig INSTANCE =
            ConfigApiJava.registerAndLoadConfig(BlackHoleConfig::new, RegisterType.CLIENT);

    public BlackHoleConfig() {
        super(ResourceLocation.fromNamespaceAndPath("blackhole", "config"));
    }

    private static Component requires(String key) {
        return Component.translatable("blackhole.config.requires." + key);
    }

    private static ValidatedColor.ColorHolder color(int r, int g, int b) {
        return new ValidatedColor(r, g, b).get();
    }

    public PresetsSection presets = new PresetsSection();
    public BlackHoleSection blackHole = new BlackHoleSection();
    public SkySection sky = new SkySection();
    public GlassSection glass = new GlassSection();
    public AnimationSection animations = new AnimationSection();
    public SoundSection sound = new SoundSection();
    public CompatSection compatibility = new CompatSection();

    public static class PresetsSection extends ConfigSection {
        public ValidatedEnum<Preset> global = new ValidatedEnum<>(Preset.DEFAULT, ValidatedEnum.WidgetType.SCROLLABLE);
        public ConfigAction applyPreset = new ConfigAction.Builder()
                .title(Component.translatable("blackhole.config.presets.applyPreset"))
                .desc(Component.translatable("blackhole.config.presets.applyPreset.desc"))
                .build(PresetManager::applySelectedPreset);
        public ConfigAction slotStatus = new ConfigAction.Builder()
                .title(PresetManager::slotStatusText)
                .desc(Component.translatable("blackhole.config.presets.slotStatus.desc"))
                .active(() -> false)
                .build(() -> {});
        public ConfigGroup ownPresets = new ConfigGroup("ownPresets");
        public ValidatedInt slot = new ValidatedInt(1, 10, 1);
        public ConfigAction saveSlot = new ConfigAction.Builder()
                .title(PresetManager::saveSlotText)
                .desc(Component.translatable("blackhole.config.presets.saveSlot.desc"))
                .build(PresetManager::saveCurrentSlot);
        public ConfigAction loadSlot = new ConfigAction.Builder()
                .title(Component.translatable("blackhole.config.presets.loadSlot"))
                .desc(Component.translatable("blackhole.config.presets.loadSlot.desc"))
                .build(PresetManager::loadCurrentSlot);
        @ConfigGroup.Pop
        public ConfigAction deleteSlot = new ConfigAction.Builder()
                .title(PresetManager::deleteSlotText)
                .desc(Component.translatable("blackhole.config.presets.deleteSlot.desc"))
                .build(PresetManager::deleteCurrentSlot);
    }

    public static class BlackHoleSection extends ConfigSection {
        public ValidatedBoolean enabled = new ValidatedBoolean(true);

        public ConfigGroup appearance = new ConfigGroup("appearance");
        public ValidatedInt quality = new ValidatedInt(4, 6, 0);
        public ValidatedInt menuScale = new ValidatedInt(70, 150, 30);
        public ValidatedCondition<Integer> deathScale = new ValidatedCondition<>(new ValidatedInt(170, 300, 80), () -> 170)
                .withCondition(this::deathEffectOn, requires("deathEffect"));
        public ValidatedFloat speed = new ValidatedFloat(0.4f, 1f, 0.01f);
        public ValidatedFloat diskBrightness = new ValidatedFloat(1f, 3f, 0.1f);
        public ValidatedFloat exposure = new ValidatedFloat(1.58f, 4f, 0.2f);
        public ValidatedFloat glow = new ValidatedFloat(1f, 3f, 0f);
        public ValidatedColor hotColor = new ValidatedColor(255, 252, 245);
        public ValidatedColor coolColor = new ValidatedColor(92, 99, 112);
        @ConfigGroup.Pop
        public ValidatedInt parallax = new ValidatedInt(40, 100, 0);

        public ConfigGroup diskStyle = new ConfigGroup("diskStyle");
        public ValidatedBoolean smokeDisk = new ValidatedBoolean(false);
        public ValidatedCondition<Integer> smokeSmoothing = new ValidatedCondition<>(new ValidatedInt(40, 100, 0), () -> 40)
                .withCondition(() -> smokeDisk.get(), requires("smokeDisk"));
        public ValidatedBoolean pixelate = new ValidatedBoolean(false);
        public ValidatedBoolean posterize = new ValidatedBoolean(false);
        public ValidatedCondition<Integer> pixelSize = new ValidatedCondition<>(new ValidatedInt(2, 8, 1), () -> 2)
                .withCondition(() -> pixelate.get(), requires("pixelate"));
        public ValidatedCondition<Integer> pixelColors = new ValidatedCondition<>(new ValidatedInt(12, 64, 2), () -> 12)
                .withCondition(() -> pixelate.get() || posterize.get(), requires("pixel"));
        @ConfigGroup.Pop
        public ValidatedCondition<Integer> pixelDither = new ValidatedCondition<>(new ValidatedInt(50, 100, 0), () -> 50)
                .withCondition(() -> pixelate.get() || posterize.get(), requires("pixel"));

        public ConfigGroup behavior = new ConfigGroup("behavior");
        public ValidatedBoolean onAllMenus = new ValidatedBoolean(true);
        public ValidatedBoolean onLoadingScreens = new ValidatedBoolean(true);
        public ValidatedBoolean loadingDisk = new ValidatedBoolean(true);
        public ValidatedBoolean idleMode = new ValidatedBoolean(true);
        public ValidatedCondition<Integer> idleDelay = new ValidatedCondition<>(new ValidatedInt(30, 600, 5), () -> 30)
                .withCondition(() -> idleMode.get(), requires("idleMode"));
        public ValidatedBoolean deathEffect = new ValidatedBoolean(true);
        @ConfigGroup.Pop
        public ValidatedCondition<Integer> deathSpeed = new ValidatedCondition<>(new ValidatedInt(100, 300, 25), () -> 100)
                .withCondition(this::deathEffectOn, requires("deathEffect"));

        private boolean deathEffectOn() {
            return deathEffect.get();
        }
    }

    public static class SkySection extends ConfigSection {
        private static final ValidatedColor.ColorHolder FALLBACK_HOT = color(255, 252, 245);
        private static final ValidatedColor.ColorHolder FALLBACK_COOL = color(92, 99, 112);

        public ValidatedBoolean enabled = new ValidatedBoolean(false);

        public ConfigGroup placement = new ConfigGroup("placement");
        public ValidatedInt visibility = new ValidatedInt(2, 3, 1);
        public ValidatedBoolean hideInRain = new ValidatedBoolean(true);
        public ValidatedBoolean followSun = new ValidatedBoolean(false);
        public ValidatedBoolean rotateWithSky = new ValidatedBoolean(false);
        public ValidatedCondition<Integer> azimuth = new ValidatedCondition<>(new ValidatedInt(135, 360, 0), () -> 135)
                .withCondition(() -> !followSun.get(), requires("followSun"));
        public ValidatedCondition<Integer> elevation = new ValidatedCondition<>(new ValidatedInt(35, 90, -20), () -> 35)
                .withCondition(() -> !followSun.get(), requires("followSun"));
        public ValidatedInt size = new ValidatedInt(100, 400, 20);
        public ValidatedInt tilt = new ValidatedInt(100, 100, 0);
        @ConfigGroup.Pop
        public ValidatedInt opacity = new ValidatedInt(100, 100, 0);

        public ConfigGroup dayNight = new ConfigGroup("dayNight");
        public ValidatedInt dayBrightness = new ValidatedInt(35, 300, 0);
        public ValidatedInt nightBrightness = new ValidatedInt(100, 300, 0);
        @ConfigGroup.Pop
        public ValidatedInt daySaturation = new ValidatedInt(55, 100, 0);

        public ConfigGroup ownLook = new ConfigGroup("ownLook");
        public ValidatedBoolean linkMenu = new ValidatedBoolean(true);
        public ValidatedCondition<Integer> quality = new ValidatedCondition<>(new ValidatedInt(3, 6, 0), () -> 3)
                .withCondition(() -> !linkMenu.get(), requires("linkMenu"));
        public ValidatedCondition<Float> speed = new ValidatedCondition<>(new ValidatedFloat(0.4f, 1f, 0.01f), () -> 0.4f)
                .withCondition(() -> !linkMenu.get(), requires("linkMenu"));
        public ValidatedCondition<Float> diskBrightness = new ValidatedCondition<>(new ValidatedFloat(1f, 3f, 0.1f), () -> 1f)
                .withCondition(() -> !linkMenu.get(), requires("linkMenu"));
        public ValidatedCondition<Float> exposure = new ValidatedCondition<>(new ValidatedFloat(1.58f, 4f, 0.2f), () -> 1.58f)
                .withCondition(() -> !linkMenu.get(), requires("linkMenu"));
        public ValidatedCondition<Float> glow = new ValidatedCondition<>(new ValidatedFloat(1f, 3f, 0f), () -> 1f)
                .withCondition(() -> !linkMenu.get(), requires("linkMenu"));
        public ValidatedCondition<ValidatedColor.ColorHolder> hotColor =
                new ValidatedCondition<>(new ValidatedColor(255, 252, 245), () -> FALLBACK_HOT)
                        .withCondition(() -> !linkMenu.get(), requires("linkMenu"));
        public ValidatedCondition<ValidatedColor.ColorHolder> coolColor =
                new ValidatedCondition<>(new ValidatedColor(92, 99, 112), () -> FALLBACK_COOL)
                        .withCondition(() -> !linkMenu.get(), requires("linkMenu"));
        public ValidatedCondition<Boolean> smokeDisk = new ValidatedCondition<>(new ValidatedBoolean(false), () -> false)
                .withCondition(() -> !linkMenu.get(), requires("linkMenu"));
        @ConfigGroup.Pop
        public ValidatedCondition<Integer> smokeSmoothing = new ValidatedCondition<>(new ValidatedInt(40, 100, 0), () -> 40)
                .withCondition(() -> !linkMenu.get() && smokeDisk.get(), requires("skySmokeDisk"));

        public ConfigGroup pixelStyle = new ConfigGroup("pixelStyle");
        public ValidatedBoolean pixelate = new ValidatedBoolean(false);
        public ValidatedBoolean posterize = new ValidatedBoolean(false);
        public ValidatedCondition<Integer> pixelSize = new ValidatedCondition<>(new ValidatedInt(3, 12, 1), () -> 3)
                .withCondition(() -> pixelate.get(), requires("pixelate"));
        public ValidatedCondition<Integer> colorLevels = new ValidatedCondition<>(new ValidatedInt(12, 64, 2), () -> 12)
                .withCondition(() -> pixelate.get() || posterize.get(), requires("pixel"));
        @ConfigGroup.Pop
        public ValidatedCondition<Integer> dither = new ValidatedCondition<>(new ValidatedInt(50, 100, 0), () -> 50)
                .withCondition(() -> pixelate.get() || posterize.get(), requires("pixel"));
    }

    public static class GlassSection extends ConfigSection {
        public ConfigGroup elements = new ConfigGroup("elements");
        public ValidatedBoolean buttons = new ValidatedBoolean(true);
        public ValidatedBoolean sliders = new ValidatedBoolean(true);
        public ValidatedBoolean extraWidgets = new ValidatedBoolean(true);
        public ValidatedBoolean tooltips = new ValidatedBoolean(true);
        @ConfigGroup.Pop
        public ValidatedBoolean toasts = new ValidatedBoolean(true);

        public ConfigGroup material = new ConfigGroup("material");
        public ValidatedColor color = new ValidatedColor(20, 22, 34);
        public ValidatedInt transparency = new ValidatedInt(50, 90, 0);
        public ValidatedInt matte = new ValidatedInt(60, 100, 0);
        @ConfigGroup.Pop
        public ValidatedInt gloss = new ValidatedInt(100, 200, 0);

        public ConfigGroup edges = new ConfigGroup("edges");
        public ValidatedInt roundness = new ValidatedInt(100, 100, 0);
        public ValidatedInt edgeGlow = new ValidatedInt(100, 200, 0);
        @ConfigGroup.Pop
        public ValidatedInt edgeWidth = new ValidatedInt(100, 300, 30);

        public ConfigGroup liquidGlass = new ConfigGroup("liquidGlass");
        public ValidatedBoolean liquid = new ValidatedBoolean(true);
        @ConfigGroup.Pop
        public ValidatedCondition<Integer> liquidStrength = new ValidatedCondition<>(new ValidatedInt(100, 200, 0), () -> 100)
                .withCondition(() -> liquid.get(), requires("liquid"));
    }

    public static class AnimationSection extends ConfigSection {
        public ValidatedBoolean enabled = new ValidatedBoolean(true);
        public ValidatedCondition<Integer> speed = new ValidatedCondition<>(new ValidatedInt(100, 300, 25), () -> 100)
                .withCondition(() -> enabled.get(), requires("animations"));

        public ConfigGroup effects = new ConfigGroup("effects");
        public ValidatedCondition<Boolean> appear = new ValidatedCondition<>(new ValidatedBoolean(true), () -> false)
                .withCondition(() -> enabled.get(), requires("animations"));
        public ValidatedCondition<Boolean> hover = new ValidatedCondition<>(new ValidatedBoolean(true), () -> false)
                .withCondition(() -> enabled.get(), requires("animations"));
        public ValidatedCondition<Boolean> textReveal = new ValidatedCondition<>(new ValidatedBoolean(true), () -> false)
                .withCondition(() -> enabled.get(), requires("animations"));
        @ConfigGroup.Pop
        public ValidatedCondition<Boolean> launchIntro = new ValidatedCondition<>(new ValidatedBoolean(true), () -> false)
                .withCondition(() -> enabled.get(), requires("animations"));
    }

    public static class SoundSection extends ConfigSection {
        public ValidatedBoolean enabled = new ValidatedBoolean(true);

        public ConfigGroup interfaceSounds = new ConfigGroup("interfaceSounds");
        public ValidatedCondition<ResourceLocation> hoverSoundId = new ValidatedCondition<>(
                ValidatedIdentifier.ofRegistry(
                        ResourceLocation.fromNamespaceAndPath("minecraft", "block.amethyst_block.chime"), BuiltInRegistries.SOUND_EVENT),
                () -> ResourceLocation.fromNamespaceAndPath("minecraft", "block.amethyst_block.chime"))
                .withCondition(() -> enabled.get(), requires("sound"));
        public ValidatedCondition<Integer> hoverPitch = new ValidatedCondition<>(new ValidatedInt(190, 200, 50), () -> 190)
                .withCondition(() -> enabled.get(), requires("sound"));
        public ValidatedCondition<Integer> hoverVolume = new ValidatedCondition<>(new ValidatedInt(100, 400, 0), () -> 100)
                .withCondition(() -> enabled.get(), requires("sound"));
        public ValidatedCondition<ResourceLocation> clickSoundId = new ValidatedCondition<>(
                ValidatedIdentifier.ofRegistry(
                        ResourceLocation.fromNamespaceAndPath("minecraft", "block.amethyst_cluster.hit"), BuiltInRegistries.SOUND_EVENT),
                () -> ResourceLocation.fromNamespaceAndPath("minecraft", "block.amethyst_cluster.hit"))
                .withCondition(() -> enabled.get(), requires("sound"));
        public ValidatedCondition<Integer> clickPitch = new ValidatedCondition<>(new ValidatedInt(160, 200, 50), () -> 160)
                .withCondition(() -> enabled.get(), requires("sound"));
        @ConfigGroup.Pop
        public ValidatedCondition<Integer> clickVolume = new ValidatedCondition<>(new ValidatedInt(100, 400, 0), () -> 100)
                .withCondition(() -> enabled.get(), requires("sound"));

        public ConfigGroup ambientSound = new ConfigGroup("ambientSound");
        public ValidatedBoolean ambient = new ValidatedBoolean(false);
        @ConfigGroup.Pop
        public ValidatedCondition<Integer> ambientVolume = new ValidatedCondition<>(new ValidatedInt(35, 100, 0), () -> 35)
                .withCondition(() -> ambient.get(), requires("ambient"));
    }

    public static class CompatSection extends ConfigSection {
        public ValidatedBoolean otherMods = new ValidatedBoolean(true);
        public ValidatedBoolean inventories = new ValidatedBoolean(false);
        public ValidatedBoolean debugLog = new ValidatedBoolean(false);
    }
}

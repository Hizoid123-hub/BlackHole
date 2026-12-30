package net.hizoid123.blackhole.client.config;

import me.fzzyhmstrs.fzzy_config.validation.ValidatedField;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedCondition;
import net.minecraft.resources.ResourceLocation;

public final class ModSettings {
    private ModSettings() {
    }

    private static BlackHoleConfig c() {
        return BlackHoleConfig.INSTANCE;
    }

    private static <T> T val(ValidatedField<T> field) {
        return field.get();
    }

    private static <T> T val(ValidatedCondition<T> field) {
        return field.getUnconditional();
    }

    private static int clamp(int v, int min, int max) {
        return Math.min(Math.max(v, min), max);
    }

    private static float percent(int v) {
        return v / 100f;
    }

    public static boolean holeEnabled()          { return val(c().blackHole.enabled); }
    public static boolean holeOnAllMenus()       { return val(c().blackHole.onAllMenus); }
    public static boolean holeOnLoadingScreens() { return val(c().blackHole.onLoadingScreens); }
    public static boolean loadingDisk()          { return val(c().blackHole.loadingDisk); }
    public static boolean idleMode()             { return val(c().blackHole.idleMode); }
    public static int idleDelaySeconds()         { return Math.max(val(c().blackHole.idleDelay), 1); }
    public static boolean deathEffect()          { return val(c().blackHole.deathEffect); }
    public static float menuScale()              { return Math.max(val(c().blackHole.menuScale), 10) / 100f; }
    public static float deathScale()             { return Math.max(val(c().blackHole.deathScale), 10) / 100f; }
    public static float deathSpeed()             { return Math.max(val(c().blackHole.deathSpeed), 10) / 100f; }

    public static boolean pixelate()      { return val(c().blackHole.pixelate); }
    public static boolean posterize()     { return val(c().blackHole.posterize); }
    public static float pixelSize()       { return Math.max(val(c().blackHole.pixelSize), 1); }
    public static int pixelColors()       { return Math.max(val(c().blackHole.pixelColors), 2); }
    public static float pixelDither()     { return Math.min(Math.max(val(c().blackHole.pixelDither) / 100f, 0f), 1f); }

    public static int quality() {
        return clamp(val(c().blackHole.quality), 0, 6);
    }

    public static float speed()           { return val(c().blackHole.speed); }
    public static float exposure()        { return val(c().blackHole.exposure); }
    public static float glow()            { return val(c().blackHole.glow); }
    public static float diskBrightness()  { return val(c().blackHole.diskBrightness); }
    public static float parallax()        { return Math.min(Math.max(val(c().blackHole.parallax), 0), 100) / 100f; }

    public static boolean smokeDisk()  { return val(c().blackHole.smokeDisk); }
    public static float smokeSmoothing() { return Math.min(Math.max(val(c().blackHole.smokeSmoothing), 0), 100) / 100f; }

    public static float[] hotRgb()  { return HOT_RGB.get(val(c().blackHole.hotColor)); }
    public static float[] coolRgb() { return COOL_RGB.get(val(c().blackHole.coolColor)); }

    public static boolean glassButtons()      { return val(c().glass.buttons); }
    public static boolean glassSliders()      { return val(c().glass.sliders); }
    public static boolean glassExtraWidgets() { return val(c().glass.extraWidgets); }
    public static boolean glassTooltips()     { return val(c().glass.tooltips); }
    public static boolean glassToasts()       { return val(c().glass.toasts); }
    public static float[] glassTintRgb()      { return GLASS_TINT_RGB.get(val(c().glass.color)); }

    public static boolean glassSound()           { return val(c().sound.enabled); }
    public static boolean ambientSound()         { return val(c().sound.ambient); }
    public static float ambientVolume()          { return Math.min(Math.max(val(c().sound.ambientVolume), 0), 100) / 100f; }
    public static ResourceLocation glassHoverSoundId() { return val(c().sound.hoverSoundId); }
    public static ResourceLocation glassClickSoundId() { return val(c().sound.clickSoundId); }
    public static float glassHoverPitch()        { return pitch(val(c().sound.hoverPitch)); }
    public static float glassClickPitch()        { return pitch(val(c().sound.clickPitch)); }
    public static float glassHoverVolume()       { return Math.max(val(c().sound.hoverVolume), 0) / 100f; }
    public static float glassClickVolume()       { return Math.max(val(c().sound.clickVolume), 0) / 100f; }

    private static float pitch(int percent) {
        return Math.min(Math.max(percent / 100f, 0.5f), 2f);
    }

    public static float glassOpacity() {
        float t = percent(val(c().glass.transparency));
        return Math.max(1.9f - 1.8f * t, 0.1f);
    }

    public static float glassRoundness()  { return Math.min(Math.max(percent(val(c().glass.roundness)), 0f), 1f); }
    public static float glassRim()        { return percent(val(c().glass.edgeGlow)); }
    public static float glassMatte()      { return Math.min(Math.max(percent(val(c().glass.matte)), 0f), 1f); }
    public static float glassGloss()      { return percent(val(c().glass.gloss)); }
    public static float glassEdgeWidth()  { return Math.max(percent(val(c().glass.edgeWidth)), 0.3f); }

    public static float liquidIntensity() {
        return val(c().glass.liquid) ? percent(val(c().glass.liquidStrength)) : 0f;
    }

    private static boolean skyLinked() {
        return val(c().sky.linkMenu);
    }

    public static boolean skyEnabled()        { return val(c().sky.enabled); }
    public static int skyVisibility()         { return clamp(val(c().sky.visibility), 1, 3); }
    public static float skyAzimuth()          { return val(c().sky.azimuth); }
    public static float skyElevation()        { return val(c().sky.elevation); }
    public static float skySize()             { return Math.max(val(c().sky.size), 20) / 100f; }
    public static boolean skyRotateWithSky()  { return val(c().sky.rotateWithSky); }
    public static boolean skyFollowSun()      { return val(c().sky.followSun); }
    public static float skyStraight()         { return 1f - Math.min(Math.max(val(c().sky.tilt), 0), 100) / 100f; }
    public static float skyOpacity()          { return Math.min(Math.max(val(c().sky.opacity), 0), 100) / 100f; }
    public static boolean skyHideInRain()     { return val(c().sky.hideInRain); }

    public static int skyQuality()            { return clamp(skyLinked() ? val(c().blackHole.quality) : val(c().sky.quality), 0, 6); }
    public static float skySpeed()            { return skyLinked() ? val(c().blackHole.speed) : val(c().sky.speed); }
    public static float skyExposure()         { return skyLinked() ? val(c().blackHole.exposure) : val(c().sky.exposure); }
    public static float skyGlow()             { return skyLinked() ? val(c().blackHole.glow) : val(c().sky.glow); }
    public static float skyDiskBrightness()   { return skyLinked() ? val(c().blackHole.diskBrightness) : val(c().sky.diskBrightness); }
    public static float[] skyHotRgb()         { return SKY_HOT_RGB.get(val(skyLinked() ? c().blackHole.hotColor : c().sky.hotColor)); }
    public static float[] skyCoolRgb()        { return SKY_COOL_RGB.get(val(skyLinked() ? c().blackHole.coolColor : c().sky.coolColor)); }
    public static boolean skySmokeDisk()      { return skyLinked() ? val(c().blackHole.smokeDisk) : val(c().sky.smokeDisk); }
    public static float skySmokeSmoothing()   { return Math.min(Math.max(skyLinked() ? val(c().blackHole.smokeSmoothing) : val(c().sky.smokeSmoothing), 0), 100) / 100f; }
    public static boolean skyPixelate()       { return val(c().sky.pixelate); }
    public static float skyPixelSize()        { return Math.max(val(c().sky.pixelSize), 1); }
    public static boolean skyPosterize()      { return val(c().sky.posterize); }
    public static int skyPixelColors()        { return Math.max(val(c().sky.colorLevels), 2); }
    public static float skyPixelDither()      { return Math.min(Math.max(val(c().sky.dither) / 100f, 0f), 1f); }
    public static float skyDayBrightness()    { return Math.max(val(c().sky.dayBrightness), 0) / 100f; }
    public static float skyNightBrightness()  { return Math.max(val(c().sky.nightBrightness), 0) / 100f; }
    public static float skyDaySaturation()    { return Math.min(Math.max(val(c().sky.daySaturation), 0), 100) / 100f; }

    public static boolean animations()     { return val(c().animations.enabled); }
    public static float animationSpeed()   { return Math.max(percent(val(c().animations.speed)), 0.05f); }
    public static boolean buttonAppear()   { return val(c().animations.appear); }
    public static boolean buttonHover()    { return val(c().animations.hover); }
    public static boolean textReveal()     { return val(c().animations.textReveal); }
    public static boolean launchIntro()    { return val(c().animations.launchIntro); }

    public static boolean styleModdedWidgets()    { return val(c().compatibility.otherMods); }
    public static boolean styleContainerScreens() { return val(c().compatibility.inventories); }
    public static boolean logWidgets()            { return val(c().compatibility.debugLog); }

    private static final RgbCache HOT_RGB = new RgbCache();
    private static final RgbCache COOL_RGB = new RgbCache();
    private static final RgbCache GLASS_TINT_RGB = new RgbCache();
    private static final RgbCache SKY_HOT_RGB = new RgbCache();
    private static final RgbCache SKY_COOL_RGB = new RgbCache();

    private static final class RgbCache {
        private int packed = -1;
        private final float[] rgb = new float[3];

        float[] get(ValidatedColor.ColorHolder col) {
            int r = col.getR();
            int g = col.getG();
            int b = col.getB();
            int key = (r << 16) | (g << 8) | b;
            if (key != packed) {
                packed = key;
                rgb[0] = r / 255f;
                rgb[1] = g / 255f;
                rgb[2] = b / 255f;
            }
            return rgb;
        }
    }
}

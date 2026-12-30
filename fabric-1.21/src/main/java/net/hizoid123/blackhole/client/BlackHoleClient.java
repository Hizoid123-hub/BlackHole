package net.hizoid123.blackhole.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.hizoid123.blackhole.client.audio.AmbientHum;
import net.hizoid123.blackhole.client.config.BlackHoleConfig;
import net.hizoid123.blackhole.client.config.preset.PresetManager;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class BlackHoleClient implements ClientModInitializer {
    public static final String MOD_ID = "blackhole";
    public static final ResourceLocation AMBIENT_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "ambient");

    @Override
    public void onInitializeClient() {
        Registry.register(BuiltInRegistries.SOUND_EVENT, AMBIENT_ID, SoundEvent.createVariableRangeEvent(AMBIENT_ID));
        PresetManager.init(BlackHoleConfig.INSTANCE);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            AmbientHum.tick();
            PresetManager.tick();
        });
    }
}

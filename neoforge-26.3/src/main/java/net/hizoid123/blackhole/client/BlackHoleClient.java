package net.hizoid123.blackhole.client;

import net.hizoid123.blackhole.client.audio.AmbientHum;
import net.hizoid123.blackhole.client.config.BlackHoleConfig;
import net.hizoid123.blackhole.client.config.preset.PresetManager;
import net.hizoid123.blackhole.client.render.glass.GlassPipelines;
import net.hizoid123.blackhole.client.render.menu.MenuHolePipelines;
import net.hizoid123.blackhole.client.render.sky.SkyHolePipelines;
import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = BlackHoleClient.MOD_ID, dist = Dist.CLIENT)
public final class BlackHoleClient {
    public static final String MOD_ID = "blackhole";
    public static final Identifier AMBIENT_ID = Identifier.fromNamespaceAndPath(MOD_ID, "ambient");
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);
    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT =
            SOUND_EVENTS.register("ambient", () -> SoundEvent.createVariableRangeEvent(AMBIENT_ID));

    public BlackHoleClient(IEventBus modBus, ModContainer container) {
        SOUND_EVENTS.register(modBus);
        modBus.addListener(BlackHoleClient::registerPipelines);
        PresetManager.init(BlackHoleConfig.INSTANCE);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        IConfigScreenFactory configScreen = (modContainer, modListScreen) ->
                ClientConfigRegistry.INSTANCE.provideScreen$fzzy_config("blackhole");
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (java.util.function.Supplier<IConfigScreenFactory>) () -> configScreen);
    }

    private static void registerPipelines(RegisterRenderPipelinesEvent event) {
        MenuHolePipelines.register(event::registerPipeline);
        SkyHolePipelines.register(event::registerPipeline);
        GlassPipelines.register(event::registerPipeline);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        AmbientHum.tick();
        PresetManager.tick();
    }
}

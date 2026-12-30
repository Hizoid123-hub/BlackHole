package net.hizoid123.blackhole.client;

import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry;
import net.hizoid123.blackhole.client.audio.AmbientHum;
import net.hizoid123.blackhole.client.config.BlackHoleConfig;
import net.hizoid123.blackhole.client.config.preset.PresetManager;
import net.hizoid123.blackhole.client.render.common.ShaderManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(BlackHoleClient.MOD_ID)
public final class BlackHoleClient {
    public static final String MOD_ID = "blackhole";
    public static final ResourceLocation AMBIENT_ID = new ResourceLocation(MOD_ID, "ambient");
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MOD_ID);
    public static final RegistryObject<SoundEvent> AMBIENT =
            SOUND_EVENTS.register("ambient", () -> SoundEvent.createVariableRangeEvent(AMBIENT_ID));

    public BlackHoleClient() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        SOUND_EVENTS.register(modBus);
        modBus.addListener(BlackHoleClient::registerReloadListeners);
        PresetManager.init(BlackHoleConfig.INSTANCE);
        MinecraftForge.EVENT_BUS.addListener(this::onClientTick);
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, screen) ->
                        ClientConfigRegistry.INSTANCE.provideScreen$fzzy_config("blackhole")));
    }

    private static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new net.minecraft.server.packs.resources.SimplePreparableReloadListener<Void>() {
            @Override
            protected Void prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
                return null;
            }

            @Override
            protected void apply(Void unused, ResourceManager resourceManager, ProfilerFiller profiler) {
                ShaderManager.reload();
            }
        });
    }

    private void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            AmbientHum.tick();
            PresetManager.tick();
        }
    }
}

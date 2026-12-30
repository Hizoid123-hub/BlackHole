package net.hizoid123.blackhole.client.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.fzzyhmstrs.fzzy_config.registry.ClientConfigRegistry;

public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> ClientConfigRegistry.INSTANCE.provideScreen$fzzy_config("blackhole");
    }
}

package dev.rickyy.jbtviewer.neoforge;

import dev.rickyy.jbtviewer.JbtTab;
import dev.rickyy.jbtviewer.ToolDefinitions;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(ToolDefinitions.MODID)
public final class JbtViewerNeoForge {

    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ToolDefinitions.MODID);

    static {
        TABS.register("tools", () -> JbtTab.configure(CreativeModeTab.builder()).build());
    }

    public JbtViewerNeoForge(IEventBus modBus) {
        TABS.register(modBus);
    }
}

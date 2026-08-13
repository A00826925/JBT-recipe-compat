package dev.rickyy.jbtviewer;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

// Shared creative-tab config. Each loader creates the builder and handles registration.
public final class JbtTab {

    private JbtTab() {}

    public static CreativeModeTab.Builder configure(CreativeModeTab.Builder builder) {
        return builder
                .title(Component.translatable("itemGroup." + ToolDefinitions.MODID + ".tools"))
                .icon(ToolDefinitions::iconStack)
                .displayItems((params, output) -> ToolDefinitions.buildAll().forEach(output::accept));
    }
}

package dev.rickyy.jbtviewer.fabric;

import dev.rickyy.jbtviewer.JbtTab;
import dev.rickyy.jbtviewer.ToolDefinitions;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

public final class JbtViewerFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        CreativeModeTab tab = JbtTab.configure(FabricItemGroup.builder()).build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath(ToolDefinitions.MODID, "tools"), tab);
    }
}

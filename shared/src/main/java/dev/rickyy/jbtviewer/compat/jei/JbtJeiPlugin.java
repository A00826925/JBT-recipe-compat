package dev.rickyy.jbtviewer.compat.jei;

import dev.rickyy.jbtviewer.ToolDefinitions;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import org.jetbrains.annotations.Nullable;

@JeiPlugin
public final class JbtJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(ToolDefinitions.MODID, "jei");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        // Distinguish tools by custom_model_data so each is its own ingredient with its own recipe.
        ISubtypeInterpreter<ItemStack> interpreter = new ISubtypeInterpreter<>() {
            @Override
            @Nullable
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                return modelDataOf(stack);
            }

            @Override
            @SuppressWarnings("deprecation")
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                Integer data = modelDataOf(stack);
                return data == null ? "" : "jbt:" + data;
            }
        };

        for (Item base : ToolDefinitions.baseItems()) {
            registration.registerSubtypeInterpreter(base, interpreter);
        }
    }

    @Nullable
    private static Integer modelDataOf(ItemStack stack) {
        if (!ToolDefinitions.isJbtStack(stack)) {
            return null;
        }
        CustomModelData cmd = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        return cmd == null ? null : cmd.value();
    }
}

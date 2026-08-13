package dev.rickyy.jbtviewer.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import dev.rickyy.jbtviewer.ToolDefinitions;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

@EmiEntrypoint
public final class JbtEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        // By default EMI treats every warped_fungus_on_a_stick (etc.) as one entry. Comparing by
        // custom_model_data splits the tools apart and lets EMI match each datapack recipe output.
        Comparison byModelData = Comparison.compareData(stack -> {
            CustomModelData cmd = stack.get(DataComponents.CUSTOM_MODEL_DATA);
            return cmd == null ? null : cmd.value();
        });
        for (Item base : ToolDefinitions.baseItems()) {
            registry.setDefaultComparison(base, byModelData);
        }

        for (ItemStack stack : ToolDefinitions.buildAll()) {
            registry.addEmiStack(EmiStack.of(stack));
        }
    }
}

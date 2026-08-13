package dev.rickyy.jbtviewer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// JBT tools are vanilla items with components stamped on them (custom_model_data, custom_name,
// custom_data). These values mirror JBT's crafting outputs (data/jbt/recipe/*.json) so we can
// rebuild each stack for the creative tab and recipe viewers.
public final class ToolDefinitions {

    public static final String MODID = "jbtviewer";

    private ToolDefinitions() {}

    public record Tool(
            Item base,
            int customModelData,
            String langKey,
            String fallback,
            Integer maxDamage,
            Integer maxStackSize,
            Map<String, Boolean> customData,
            boolean reachModifier
    ) {}

    private static Map<String, Boolean> data(Object... kv) {
        Map<String, Boolean> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], (Boolean) kv[i + 1]);
        }
        return m;
    }

    public static final List<Tool> TOOLS = List.of(
            new Tool(Items.WARPED_FUNGUS_ON_A_STICK, 102201, "jbt:iron_trowel",    "Iron Trowel",      750,  null, data("jbt_trowel", true, "jbt_trowel_iron", true),    false),
            new Tool(Items.WARPED_FUNGUS_ON_A_STICK, 102203, "jbt:diamond_trowel", "Diamond Trowel",   4500, null, data("jbt_trowel", true, "jbt_trowel_diamond", true), false),
            new Tool(Items.WARPED_FUNGUS_ON_A_STICK, 102202, "jbt:iron_chisel",    "Iron Chisel",      350,  null, data("jbt_chisel", true, "jbt_chisel_iron", true),    false),
            new Tool(Items.WARPED_FUNGUS_ON_A_STICK, 102204, "jbt:diamond_chisel", "Diamond Chisel",   2100, null, data("jbt_chisel", true, "jbt_chisel_diamond", true), false),
            new Tool(Items.IRON_PICKAXE,             102211, "jbt:hammer",         "Hammer",           1800, null, data("jbt_hammer", true),                             false),
            new Tool(Items.WARPED_FUNGUS_ON_A_STICK, 1022097, "jbt:wrench",        "Block Wrench",     5000, null, data("jbt_wrench", true),                             false),
            new Tool(Items.CARVED_PUMPKIN,           102205, "jbt:hardhat",        "Hardhat",          null, 1,    Map.of(),                                             true),
            new Tool(Items.WARPED_FUNGUS_ON_A_STICK, 1022091, "jbt:flask",         "Experience Flask", null, null, data("jbt_flask", true),                              false),
            new Tool(Items.WARPED_FUNGUS_ON_A_STICK, 102209, "jbt:grass",          "Grass Starter",    10,   null, data("jbt_grass", true),                              false),
            new Tool(Items.RABBIT_FOOT,              1022095, "jbt:magnet",        "Item Magnet",      null, 1,    data("jbt_magnet", true),                             false),
            new Tool(Items.WARPED_FUNGUS_ON_A_STICK, 102207, "jbt:bag",            "Mob Bag",          null, null, data("jbt_bag", true),                                false),
            new Tool(Items.LADDER,                   1022099, "jbt:ladder",        "Rope Ladder",      null, null, data("jbt_ladder", true),                             false),
            new Tool(Items.WARPED_FUNGUS_ON_A_STICK, 1022095, "jbt:tape",          "Tape Measure",     null, null, data("jbt_tape", true, "jbt_tape_open", false),       false),
            new Tool(Items.WARPED_FUNGUS_ON_A_STICK, 102206, "jbt:bucket",         "Void Bucket",      null, null, data("jbt_bucket", true),                             false),
            new Tool(Items.BUNDLE,                   1022095, "jbt:bundle",         "Void Bundle",      null, null, data("jbt_bundle", true),                             false)
    );

    public static ItemStack buildStack(Tool tool) {
        ItemStack stack = new ItemStack(tool.base());

        stack.set(DataComponents.CUSTOM_NAME,
                Component.translatableWithFallback(tool.langKey(), tool.fallback())
                        .withStyle(style -> style.withItalic(false)));

        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(tool.customModelData()));

        if (!tool.customData().isEmpty()) {
            CompoundTag tag = new CompoundTag();
            tool.customData().forEach(tag::putBoolean);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }

        if (tool.maxDamage() != null) {
            stack.set(DataComponents.MAX_DAMAGE, tool.maxDamage());
            stack.set(DataComponents.DAMAGE, 0);
        }

        if (tool.maxStackSize() != null) {
            stack.set(DataComponents.MAX_STACK_SIZE, tool.maxStackSize());
        }

        if (tool.reachModifier()) {
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                    .add(Attributes.BLOCK_INTERACTION_RANGE,
                            new AttributeModifier(
                                    ResourceLocation.fromNamespaceAndPath(MODID, "hardhat_reach"),
                                    2.0D, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.HEAD)
                    .build());
        }

        return stack;
    }

    public static List<ItemStack> buildAll() {
        List<ItemStack> stacks = new ArrayList<>(TOOLS.size());
        for (Tool tool : TOOLS) {
            stacks.add(buildStack(tool));
        }
        return stacks;
    }

    public static ItemStack iconStack() {
        for (Tool tool : TOOLS) {
            if (tool.langKey().equals("jbt:wrench")) {
                return buildStack(tool);
            }
        }
        return buildStack(TOOLS.get(0));
    }

    public static Set<Item> baseItems() {
        Set<Item> items = new LinkedHashSet<>();
        for (Tool tool : TOOLS) {
            items.add(tool.base());
        }
        return items;
    }

    // Matches a stack against the known tools by base item + custom_model_data, so viewer
    // integrations never touch unrelated stacks of the same vanilla items.
    public static boolean isJbtStack(ItemStack stack) {
        CustomModelData cmd = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        if (cmd == null) {
            return false;
        }
        for (Tool tool : TOOLS) {
            if (tool.base() == stack.getItem() && tool.customModelData() == cmd.value()) {
                return true;
            }
        }
        return false;
    }
}

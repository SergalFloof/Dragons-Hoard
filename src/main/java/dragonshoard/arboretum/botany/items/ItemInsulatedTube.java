package dragonshoard.arboretum.botany.items;

import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.ICircuit;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.core.circuits.SolderManager;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.arboretum.core.items.ItemCore;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;

public class ItemInsulatedTube extends ItemCore implements IColoredItem {

    public ItemInsulatedTube() {
        super("insulated_tube");
    }

    private static com.google.common.collect.Multimap<ICircuitLayout, ICircuit> getCircuits(
        ItemStack itemStack
    ) {
        com.google.common.collect.Multimap<ICircuitLayout, ICircuit> circuits =
            com.google.common.collect.ArrayListMultimap.create();

        if (ChipsetManager.circuitRegistry == null) {
            return circuits;
        }

        Collection<ICircuitLayout> allLayouts =
            ChipsetManager.circuitRegistry.getRegisteredLayouts().values();

        for (ICircuitLayout circuitLayout : allLayouts) {
            ICircuit circuit = SolderManager.getCircuit(circuitLayout, itemStack);

            if (circuit != null) {
                circuits.put(circuitLayout, circuit);
            }
        }

        return circuits;
    }

    public static String getInsulate(ItemStack stack) {
        return EnumTubeInsulate.get(stack.getDamageValue()).getDisplayName();
    }

    public static ItemStack getInsulateStack(ItemStack stack) {
        return EnumTubeInsulate.get(stack.getDamageValue()).getStack();
    }

    /**
     * Adds every material and insulation combination to the creative inventory.
     * Call this from the Botany creative-tab contents event.
     */
    public void addCreativeItems(List<ItemStack> items) {
        for (EnumTubeMaterial material : EnumTubeMaterial.values()) {
            for (EnumTubeInsulate insulation : EnumTubeInsulate.values()) {
                int damage = material.ordinal() + insulation.ordinal() * 128;
                ItemStack stack = new ItemStack(this, 1);
                stack.setDamageValue(damage);
                items.add(stack);
            }
        }
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        for (EnumTubeMaterial material : EnumTubeMaterial.values()) {
            for (EnumTubeInsulate insulation : EnumTubeInsulate.values()) {
                int damage = material.ordinal() + insulation.ordinal() * 128;
                manager.registerItemModel(
                        item,
                        damage,
                        Constants.ASSETS,
                        "insulated_tube"
                );
            }
        }
    }

    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        int damage = stack.getDamageValue();

        if (tintIndex == 0) {
            return 0xFFFFFF;
        }

        if (tintIndex == 1) {
            return EnumTubeMaterial.get(damage).getColor();
        }

        return EnumTubeInsulate.get(damage).getColor();
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltip,
        TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        var circuits = getCircuits(stack);

        if (!circuits.isEmpty()) {
            if (Screen.hasShiftDown()) {
                for (ICircuitLayout circuitLayout : circuits.keySet()) {
                    String layoutName = circuitLayout.getUsage();

                    tooltip.add(
                        Component.literal(layoutName)
                            .withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE)
                    );

                    for (ICircuit circuit : circuits.get(circuitLayout)) {
                        List<String> circuitTooltip = new java.util.ArrayList<>();
                        circuit.addTooltip(circuitTooltip);

                        for (String line : circuitTooltip) {
                            tooltip.add(Component.literal(line));
                        }
                    }
                }
            } else {
                tooltip.add(
                    Component.literal(
                        "<" + Translator.translateToLocal("for.gui.tooltip.tmi") + ">"
                    ).withStyle(ChatFormatting.ITALIC)
                );
            }
        } else {
            tooltip.add(
                Component.literal(
                    "<" + Translator.translateToLocal("for.gui.noeffect") + ">"
                )
            );
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        int damage = stack.getDamageValue();

        String name = Translator.translateToLocalUnformatted("item.botany.insulated_tube.name");
        name = name.replaceFirst("%s", java.util.regex.Matcher.quoteReplacement(
            EnumTubeMaterial.get(damage).getDisplayName()
        ));
        name = name.replaceFirst("%s", java.util.regex.Matcher.quoteReplacement(
            EnumTubeInsulate.get(damage).getDisplayName()
        ));

        return Component.literal(name);
    }
}
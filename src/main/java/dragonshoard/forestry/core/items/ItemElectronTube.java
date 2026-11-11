package dragonshoard.forestry.core.items;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.ICircuit;
import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.core.circuits.SolderManager;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.utils.ItemTooltipUtil;
import dragonshoard.forestry.core.utils.Translator;

public class ItemElectronTube extends ItemOverlay {

    public ItemElectronTube() {
        super(EnumElectronTube.VALUES);
    }

    @Override
    public void appendHoverText(
            ItemStack itemStack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(itemStack, level, tooltip, flag);

        Multimap<ICircuitLayout, ICircuit> circuits = getCircuits(itemStack);

        if (!circuits.isEmpty()) {
            if (Screen.hasShiftDown()) {
                for (ICircuitLayout circuitLayout : circuits.keySet()) {
                    String circuitLayoutName = circuitLayout.getUsage();

                    tooltip.add(Component.literal(circuitLayoutName)
                            .withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE));

                    for (ICircuit circuit : circuits.get(circuitLayout)) {
                        List<String> circuitTooltip = new java.util.ArrayList<>();
                        circuit.addTooltip(circuitTooltip);

                        for (String line : circuitTooltip) {
                            tooltip.add(Component.literal(line));
                        }
                    }
                }
            } else {
                ItemTooltipUtil.addShiftInformation(itemStack, level, tooltip, flag);
            }
        } else {
            tooltip.add(Component.literal(
                    "<" + Translator.translateToLocal("for.gui.noeffect") + ">"
            ));
        }
    }

   

    private static Multimap<ICircuitLayout, ICircuit> getCircuits(ItemStack itemStack) {
        Multimap<ICircuitLayout, ICircuit> circuits = ArrayListMultimap.create();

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

    public ItemStack get(EnumElectronTube type, int amount) {
        return createOverlayStack(type.ordinal(), amount);
    }
}

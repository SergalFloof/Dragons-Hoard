package dragonshoard.forestry.core.genetics;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.core.items.ItemForestry;
import dragonshoard.forestry.core.utils.Translator;

public abstract class ItemGE extends ItemForestry {

	protected ItemGE() {
	    super();
	}

    @Nullable
    public abstract IIndividual getIndividual(ItemStack itemStack);

    protected abstract IAlleleSpecies getSpecies(ItemStack itemStack);

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }


    @Override
    public boolean isFoil(ItemStack stack) {
        if (!stack.hasTag()) {
            // Villager trade wildcard bees.
            return false;
        }

        IAlleleSpecies species = getSpecies(stack);
        return species != null && species.hasEffect();
    }

    @Override
    public void appendHoverText(
            ItemStack itemStack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        if (!itemStack.hasTag()) {
            return;
        }

        IIndividual individual = getIndividual(itemStack);

        if (individual != null && individual.isAnalyzed()) {
            if (Screen.hasShiftDown()) {
            	List<String> individualTooltip = new java.util.ArrayList<>();
            	individual.addTooltip(individualTooltip);

            	for (String line : individualTooltip) {
            	    tooltip.add(Component.literal(line));
            	}
            } else {
                tooltip.add(Component.literal("<")
                        .append(Translator.translateToLocal("for.gui.tooltip.tmi"))
                        .append("> ")
                        .withStyle(ChatFormatting.ITALIC));
            }
        } else {
            tooltip.add(Component.literal("<")
                    .append(Translator.translateToLocal("for.gui.unknown"))
                    .append(">"));
        }
    }

    @Nullable
    @Override
    public String getCreatorModId(ItemStack itemStack) {
        IAlleleSpecies species = getSpecies(itemStack);
        return species == null ? null : species.getModID();
    }
}
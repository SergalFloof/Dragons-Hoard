package dragonshoard.forestry.core.gui.fieldkit;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.machines.inventory.ValidatorSprite;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class SlotValidatorIndividual extends SlotValidator {
	public SlotValidatorIndividual(@Nullable ValidatorSprite icon) {
		super(icon);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("binniecore.gui.fieldkit.individual");
	}

	@Override
	public boolean isValid(ItemStack value) {
		return AlleleManager.alleleRegistry.isIndividual(value) || Binnie.GENETICS.getConversion(value) != null;
	}
}

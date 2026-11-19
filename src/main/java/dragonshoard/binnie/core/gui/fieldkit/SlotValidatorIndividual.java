package dragonshoard.binnie.core.gui.fieldkit;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.machines.inventory.SlotValidator;
import dragonshoard.binnie.core.machines.inventory.ValidatorSprite;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.genetics.AlleleManager;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

public class SlotValidatorIndividual extends SlotValidator {
	public SlotValidatorIndividual(@Nullable ValidatorSprite icon) {
		super(icon);
	}

	@Override
	public String getTooltip() {
		return I18N.localise("binniecore.gui.fieldkit.individual");
	}

	@Override
	public boolean isValid(ItemStack value) {
		return AlleleManager.alleleRegistry.isIndividual(value) || dragonshoard.binnie.GENETICS.getConversion(value) != null;
	}
}

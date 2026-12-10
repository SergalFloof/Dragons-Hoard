package dragonshoard.forestry.core.gui.fieldkit;

import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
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
		return Translator.translateToLocal("dragonshoard.forestry.gui.fieldkit.individual");
	}

	@Override
	public boolean isValid(ItemStack value) {
	    final ManagerGenetics genetics =
	            ForestryManagerBase.getManager(ManagerGenetics.class);

	    return AlleleManager.alleleRegistry.isIndividual(value)
	            || genetics.getConversion(value) != null;
	}
}

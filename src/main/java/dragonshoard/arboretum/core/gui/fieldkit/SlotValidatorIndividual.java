package dragonshoard.arboretum.core.gui.fieldkit;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.core.machines.inventory.ValidatorSprite;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class SlotValidatorIndividual extends SlotValidator {
	public SlotValidatorIndividual(@Nullable ValidatorSprite icon) {
		super(icon);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("dragonshoard.arboretum.gui.fieldkit.individual");
	}

	@Override
	public boolean isValid(ItemStack value) {
	    final ManagerGenetics genetics =
	            ForestryManagerBase.getManager(ManagerGenetics.class);

	    return AlleleManager.alleleRegistry.isIndividual(value)
	            || genetics.getConversion(value) != null;
	}
}

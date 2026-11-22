package dragonshoard.forestry.genetics.machine.splicer;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import net.minecraft.item.ItemStack;

public class ValidatorIndividualInoculate extends SlotValidator {
	public ValidatorIndividualInoculate() {
		super(null);
	}

	@Override
	public boolean isValid(final ItemStack object) {
		final ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(object);
		return root != null && dragonshoard.binnie.GENETICS.getSystem(root).isDNAManipulable(object);
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("genetics.machine.adv_machine.splicer.tooltips.slots.individual");
	}
}

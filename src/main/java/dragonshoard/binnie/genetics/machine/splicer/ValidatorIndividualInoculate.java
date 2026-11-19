package dragonshoard.binnie.genetics.machine.splicer;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.machines.inventory.SlotValidator;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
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
		return I18N.localise("genetics.machine.adv_machine.splicer.tooltips.slots.individual");
	}
}

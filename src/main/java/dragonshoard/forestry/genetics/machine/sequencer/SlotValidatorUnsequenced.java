package dragonshoard.forestry.genetics.machine.sequencer;

import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.genetics.genetics.SequencerItem;
import dragonshoard.forestry.genetics.modules.ModuleCore;
import dragonshoard.forestry.genetics.modules.ModuleMachine;
import net.minecraft.world.item.ItemStack;

public class SlotValidatorUnsequenced extends SlotValidator {
	public SlotValidatorUnsequenced() {
		super(ModuleMachine.getSpriteSequencer());
	}

	@Override
	public boolean isValid(final ItemStack itemStack) {
		if (itemStack.getItem() == ModuleCore.itemSequencer) {
			final SequencerItem seq = SequencerItem.create(itemStack);
			return seq != null && seq.getSequenced() < 100;
		}
		return false;
	}

	@Override
	public String getTooltip() {
		return Translator.translateToLocal("genetics.machine.sequencer.tooltips.slots.unsequenced.dna");
	}
}

package dragonshoard.binnie.genetics.machine.sequencer;

import dragonshoard.binnie.core.util.I18N;
import dragonshoard.binnie.genetics.genetics.SequencerItem;
import dragonshoard.binnie.genetics.modules.ModuleCore;
import dragonshoard.binnie.genetics.modules.ModuleMachine;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import net.minecraft.item.ItemStack;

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

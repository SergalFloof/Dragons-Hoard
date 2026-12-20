package dragonshoard.arboretum.genetics.machine.sequencer;

import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.genetics.genetics.SequencerItem;
import dragonshoard.arboretum.genetics.modules.ModuleCore;
import dragonshoard.arboretum.genetics.modules.ModuleMachine;
import dragonshoard.core.util.Translator;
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

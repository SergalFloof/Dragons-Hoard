package dragonshoard.binnie.extrabees.machines.mutator;

import dragonshoard.binnie.extrabees.utils.ComponentBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.apiculture.inventory.AlvearyMutationHandler;
import dragonshoard.forestry.core.machines.Machine;
import net.minecraft.world.item.ItemStack;

public class ComponentMutatorModifier extends ComponentBeeModifier implements IBeeModifier, IBeeListener {
	public ComponentMutatorModifier(final Machine machine) {
		super(machine);
	}

	@Override
	public float getMutationModifier(final IBeeGenome genome, final IBeeGenome mate, final float currentModifier) {
		ItemStack mutator = this.getUtil().getStack(AlvearyMutator.SLOT_MUTATOR);
		final float mult = AlvearyMutationHandler.getMutationMult(mutator);
		return Math.min(mult * currentModifier, 15f);
	}

	@Override
	public void onQueenDeath() {
		this.getUtil().decreaseStack(AlvearyMutator.SLOT_MUTATOR, 1);
	}
}

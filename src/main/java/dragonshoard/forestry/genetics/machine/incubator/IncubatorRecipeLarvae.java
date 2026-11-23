
package dragonshoard.forestry.genetics.machine.incubator;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.core.machines.MachineUtil;
import dragonshoard.forestry.genetics.item.GeneticLiquid;
import dragonshoard.forestry.registration.ItemRegistration;

import net.minecraft.world.item.ItemStack;

public class IncubatorRecipeLarvae extends IncubatorRecipe {

    public IncubatorRecipeLarvae(final ItemStack beeLarvae) {
        super(
                beeLarvae,
                GeneticLiquid.GrowthMedium.get(50),
                null,
                1.0F,
                0.05F
        );
    }

    @Override
    public ItemStack getOutputStack(final MachineUtil machine) {
        final ItemStack larvae = machine.getStack(Incubator.SLOT_INCUBATOR);

        if (BeeManager.beeRoot == null) {
            return ItemStack.EMPTY;
        }

        final IBee bee = BeeManager.beeRoot.getMember(larvae);

        if (bee == null) {
            return ItemStack.EMPTY;
        }

        return BeeManager.beeRoot.getMemberStack(
                bee,
                EnumBeeType.DRONE
        );
    }

    @Override
    public ItemStack getExpectedOutput() {
        return new ItemStack(ItemRegistration.BEE_DRONE_GE.get());
    }
}

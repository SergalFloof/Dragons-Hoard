
package dragonshoard.binnie.extratrees.integration.jei.lumbermill;

import dragonshoard.binnie.extratrees.items.ExtraTreeItems;
import dragonshoard.binnie.extratrees.machines.lumbermill.LumbermillLogic;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

public class LumbermillRecipeWrapper {

    private static final FluidStack WATER = new FluidStack(
            Fluids.WATER,
            LumbermillLogic.WATER_PER_TICK * LumbermillLogic.PROCESS_LENGTH
    );

    private final ItemStack inputLog;
    private final ItemStack outputPlanks;

    public LumbermillRecipeWrapper(ItemStack inputLog, ItemStack outputPlanks) {
        this.inputLog = inputLog;
        this.outputPlanks = outputPlanks;
    }

    public ItemStack getInputLog() {
        return inputLog;
    }

    public FluidStack getWater() {
        return WATER.copy();
    }

    public ItemStack getBark() {
        return ExtraTreeItems.Bark.get(2);
    }

    public ItemStack getOutputPlanks() {
        return outputPlanks;
    }

    public ItemStack getSawdust() {
        return ExtraTreeItems.SAWDUST.get(2);
    }
}

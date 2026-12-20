
package dragonshoard.arboretum.farming.triggers;

import dragonshoard.arboretum.core.fluids.ITankManager;
import dragonshoard.arboretum.core.triggers.Trigger;
import dragonshoard.arboretum.farming.tiles.TileFarmHatch;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.fluids.IFluidTank;

public class TriggerLowLiquid extends Trigger {

    private final float threshold;

    public TriggerLowLiquid(String tag, float threshold) {
        super(tag, "lowLiquid", "low_liquid");
        this.threshold = threshold;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " < " + threshold * 100 + "%";
    }

    @Override
    public boolean isTriggerActive(BlockEntity blockEntity) {
        if (!(blockEntity instanceof TileFarmHatch tileHatch)) {
            return false;
        }

        ITankManager tankManager = tileHatch.getMultiblockLogic()
                .getController()
                .getTankManager();

        IFluidTank tank = tankManager.getTank(0);

        if (tank.getCapacity() == 0) {
            return false;
        }

        return (float) tank.getFluidAmount() / tank.getCapacity() <= threshold;
    }
}

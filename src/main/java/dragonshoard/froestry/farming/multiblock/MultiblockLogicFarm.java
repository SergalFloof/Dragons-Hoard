
package forestry.farming.multiblock;

import net.minecraft.world.level.Level;

import forestry.api.multiblock.IMultiblockLogicFarm;
import forestry.core.multiblock.MultiblockLogic;

public class MultiblockLogicFarm extends MultiblockLogic<IFarmControllerInternal>
        implements IMultiblockLogicFarm {

    public MultiblockLogicFarm() {
        super(IFarmControllerInternal.class);
    }

    @Override
    public IFarmControllerInternal getController() {
        if (controller != null) {
            return controller;
        }

        return FakeFarmController.instance;
    }

    @Override
    public IFarmControllerInternal createNewController(Level level) {
        return new FarmController(level);
    }
}

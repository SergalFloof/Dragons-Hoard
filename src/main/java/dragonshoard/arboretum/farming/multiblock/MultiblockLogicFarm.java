
package dragonshoard.arboretum.farming.multiblock;

import dragonshoard.arboretum.api.multiblock.IMultiblockLogicFarm;
import dragonshoard.arboretum.core.multiblock.MultiblockLogic;
import net.minecraft.world.level.Level;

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

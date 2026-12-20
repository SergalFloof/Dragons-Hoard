
package dragonshoard.arboretum.apiculture.multiblock;

import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.api.multiblock.IMultiblockLogicAlveary;
import dragonshoard.arboretum.core.multiblock.MultiblockLogic;
import net.minecraft.world.level.Level;

public class MultiblockLogicAlveary
        extends MultiblockLogic<IAlvearyControllerInternal>
        implements IMultiblockLogicAlveary {

    public MultiblockLogicAlveary() {
        super(IAlvearyControllerInternal.class);
    }

    @Override
    public IAlvearyControllerInternal getController() {
        if (super.isConnected()) {
            return controller;
        }

        return FakeAlvearyController.INSTANCE;
    }

    @Override
    public IAlvearyControllerInternal createNewController(Level level) {
        return new AlvearyController(level);
    }

    @Override
    public void becomeMultiblockSaveDelegate() {
        super.becomeMultiblockSaveDelegate();

        IClimateListener listener = getController().getClimateListener();
        listener.markLocatableDirty();
    }

    @Override
    public void forfeitMultiblockSaveDelegate() {
        super.forfeitMultiblockSaveDelegate();

        IClimateListener listener = getController().getClimateListener();
        listener.markLocatableDirty();
    }
}

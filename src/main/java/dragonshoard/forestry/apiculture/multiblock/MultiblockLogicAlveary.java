
package forestry.apiculture.multiblock;

import net.minecraft.world.level.Level;

import forestry.api.climate.IClimateListener;
import forestry.api.multiblock.IMultiblockLogicAlveary;
import forestry.core.multiblock.MultiblockLogic;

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


package dragonshoard.arboretum.apiculture.trigger;

import dragonshoard.arboretum.api.core.IErrorLogicSource;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.triggers.Trigger;
import net.minecraft.world.level.block.entity.BlockEntity;

public class TriggerMissingDrone extends Trigger {

    public TriggerMissingDrone() {
        super("missingDrone", "missing_drone");
    }

    /**
     * Returns true if the tile has the missing drone error.
     */
    @Override
    public boolean isTriggerActive(BlockEntity blockEntity) {
        if (!(blockEntity instanceof IErrorLogicSource errorSource)) {
            return false;
        }

        return errorSource.getErrorLogic().contains(EnumErrorCode.NO_DRONE);
    }
}


package forestry.apiculture.trigger;

import net.minecraft.world.level.block.entity.BlockEntity;

import forestry.api.core.IErrorLogicSource;
import forestry.core.errors.EnumErrorCode;
import forestry.core.triggers.Trigger;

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

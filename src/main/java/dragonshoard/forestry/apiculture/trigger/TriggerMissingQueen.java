
package forestry.apiculture.trigger;

import net.minecraft.world.level.block.entity.BlockEntity;

import forestry.api.core.IErrorLogicSource;
import forestry.core.errors.EnumErrorCode;
import forestry.core.triggers.Trigger;

public class TriggerMissingQueen extends Trigger {

    public TriggerMissingQueen() {
        super("missingQueen", "missing_queen");
    }

    /**
     * Returns true if the tile has the missing queen error.
     */
    @Override
    public boolean isTriggerActive(BlockEntity blockEntity) {
        if (!(blockEntity instanceof IErrorLogicSource errorSource)) {
            return false;
        }

        return errorSource.getErrorLogic().contains(EnumErrorCode.NO_QUEEN);
    }
}

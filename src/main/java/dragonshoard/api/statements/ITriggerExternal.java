package dragonshoard.api.statements;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ITriggerExternal extends ITrigger {

    boolean isTriggerActive(
            BlockEntity blockEntity,
            Direction direction,
            IStatementContainer container,
            IStatementParameter[] parameters
    );
}
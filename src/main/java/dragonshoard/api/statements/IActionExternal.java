package dragonshoard.api.statements;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface IActionExternal extends IAction {

    void actionActivate(
            BlockEntity blockEntity,
            Direction direction,
            IStatementContainer container,
            IStatementParameter[] parameters
    );
}
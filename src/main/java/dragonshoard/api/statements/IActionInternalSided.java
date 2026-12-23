package dragonshoard.api.statements;

import net.minecraft.core.Direction;

public interface IActionInternalSided extends IAction {

    void actionActivate(
            Direction direction,
            IStatementContainer container,
            IStatementParameter[] parameters
    );
}
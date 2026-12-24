package dragonshoard.api.statements;

import net.minecraft.core.Direction;

public interface ITriggerExternalOverride {

    Result override(
            Direction direction,
            IStatementContainer container,
            ITriggerExternal trigger,
            IStatementParameter[] parameters
    );

    enum Result {
        TRUE,
        FALSE,
        IGNORE
    }
}
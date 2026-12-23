package dragonshoard.api.statements;

import net.minecraft.core.Direction;

public interface ITriggerInternalSided extends ITrigger {

    boolean isTriggerActive(
            Direction direction,
            IStatementContainer container,
            IStatementParameter[] parameters
    );
}
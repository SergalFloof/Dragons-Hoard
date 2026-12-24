package dragonshoard.api.statements.containers;

import dragonshoard.api.statements.IStatementContainer;
import net.minecraft.core.Direction;

public interface ISidedStatementContainer extends IStatementContainer {

    Direction getSide();
}
package dragonshoard.api.statements.containers;

import net.minecraft.core.Direction;

public interface IRedstoneStatementContainer {

    int getRedstoneInput(Direction direction);

    boolean setRedstoneOutput(Direction direction, int power);
}
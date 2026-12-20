package dragonshoard.computers.shared.common;

import net.minecraft.core.Direction;

public interface IDirectionalTile
{
    Direction getDirection();

    void setDirection(Direction dir);
}
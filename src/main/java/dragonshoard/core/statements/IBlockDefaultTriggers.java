package dragonshoard.core.statements;

import net.minecraft.core.Direction;

public interface IBlockDefaultTriggers {

    boolean blockInventoryTriggers(Direction side);

    boolean blockFluidHandlerTriggers(Direction side);
}
package dragonshoard.arboretum.api.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface IBlockPosPredicate {
	boolean test(Level level, BlockPos blockPos);
}
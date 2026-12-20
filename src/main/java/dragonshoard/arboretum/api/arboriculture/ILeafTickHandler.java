package dragonshoard.arboretum.api.arboriculture;

import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface ILeafTickHandler {

	boolean onRandomLeafTick(ITree tree, Level level, Random rand, BlockPos pos, boolean isDestroyed);
}
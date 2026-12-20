package dragonshoard.arboretum.apiculture.flowers;

import java.util.Collection;

import dragonshoard.arboretum.api.genetics.IFlowerGrowthHelper;
import dragonshoard.arboretum.api.genetics.IFlowerGrowthRule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class GrowthRuleNone implements IFlowerGrowthRule {

	@Override
	public boolean growFlower(IFlowerGrowthHelper helper, String flowerType, Level level, BlockPos pos) {
		return true;
	}

	@Override
	public boolean growFlower(IFlowerGrowthHelper helper, String flowerType, Level level, BlockPos pos, Collection<BlockState> potentialFlowers) {
		return true;
	}
}

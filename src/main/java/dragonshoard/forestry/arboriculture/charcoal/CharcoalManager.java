
package dragonshoard.forestry.arboriculture.charcoal;

import com.google.common.base.Preconditions;

import java.util.Collection;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.arboriculture.ICharcoalManager;
import dragonshoard.forestry.api.arboriculture.ICharcoalPileWall;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.core.config.Config;

public class CharcoalManager implements ICharcoalManager {

    private final List<ICharcoalPileWall> walls = TreeManager.pileWalls;

    @Override
    public void registerWall(Block block, int amount) {
        Preconditions.checkNotNull(block, "block must not be null.");
        validateAmount(amount);

        walls.add(new CharcoalPileWall(block, amount));
    }

    @Override
    public void registerWall(BlockState blockState, int amount) {
        Preconditions.checkNotNull(blockState, "block state must not be null.");
        validateAmount(amount);

        walls.add(new CharcoalPileWall(blockState, amount));
    }

    @Override
    public void registerWall(ICharcoalPileWall wall) {
        walls.add(Preconditions.checkNotNull(wall, "wall must not be null."));
    }

    @Override
    public boolean removeWall(Block block) {
        Preconditions.checkNotNull(block, "block must not be null.");
        return removeWall(block.defaultBlockState());
    }

    @Override
    public boolean removeWall(BlockState state) {
        Preconditions.checkNotNull(state, "block state must not be null.");

        for (ICharcoalPileWall wall : walls) {
            if (wall.matches(state)) {
                return walls.remove(wall);
            }
        }

        return false;
    }

    @Override
    public Collection<ICharcoalPileWall> getWalls() {
        return walls;
    }

    private static void validateAmount(int amount) {
        Preconditions.checkArgument(
            amount > -Config.charcoalAmountBase
                && amount < 63 - Config.charcoalAmountBase,
            "amount must be bigger than -%s and smaller than %s.",
            Config.charcoalAmountBase,
            63 - Config.charcoalAmountBase
        );
    }
}

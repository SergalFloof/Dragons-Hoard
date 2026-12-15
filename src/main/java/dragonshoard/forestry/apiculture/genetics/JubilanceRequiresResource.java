
package dragonshoard.forestry.apiculture.genetics;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IJubilanceProvider;

public class JubilanceRequiresResource implements IJubilanceProvider {

    private final Set<BlockState> acceptedBlockStates = new HashSet<>();

    public JubilanceRequiresResource(BlockState... acceptedBlockStates) {
        Collections.addAll(this.acceptedBlockStates, acceptedBlockStates);
    }

    @Override
    public boolean isJubilant(
            IAlleleBeeSpecies species,
            IBeeGenome genome,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();
        BlockPos pos = housing.getCoordinates();

        BlockState blockState;

        do {
            pos = pos.below();

            if (!level.hasChunkAt(pos)) {
                return false;
            }

            blockState = level.getBlockState(pos);

        } while (CoreBlockEntityUtil.getTile(level, pos) instanceof IBeeHousing
                && pos.getY() > level.getMinBuildHeight());

        return acceptedBlockStates.contains(blockState);
    }
}

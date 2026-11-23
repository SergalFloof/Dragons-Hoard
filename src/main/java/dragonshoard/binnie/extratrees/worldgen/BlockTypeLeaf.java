
package dragonshoard.binnie.extratrees.worldgen;

import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.world.ITreeGenData;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class BlockTypeLeaf implements WorldGenBlockType {

    @Nullable
    private final GameProfile owner;

    public BlockTypeLeaf(@Nullable GameProfile owner) {
        this.owner = owner;
    }

    @Override
    public void setBlock(
            Level world,
            ITreeGenData tree,
            BlockPos pos,
            RandomSource random
    ) {
        tree.setLeaves(world, owner, pos, random);
    }
}


package dragonshoard.arboretum.arboriculture.worldgen;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.world.ITreeGenData;

public class TreeBlockTypeLeaf implements ITreeBlockType {

    private final ITreeGenData tree;

    @Nullable
    private final GameProfile owner;

    public TreeBlockTypeLeaf(
            ITreeGenData tree,
            @Nullable GameProfile owner) {
        this.tree = tree;
        this.owner = owner;
    }

    @Override
    public void setDirection(Direction direction) {
        // Leaves do not have a directional placement requirement.
    }

    @Override
    public boolean setBlock(Level level, BlockPos pos) {
        return tree.setLeaves(level, owner, pos);
    }
}

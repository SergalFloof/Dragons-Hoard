package dragonshoard.forestry.core.blocks;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.tiles.TileForestry;

public interface IMachineProperties<T extends TileForestry>
        extends StringRepresentable {

    Class<T> getTeClass();

    void registerTileEntity();

    @OnlyIn(Dist.CLIENT)
    void registerModel(Item item, IModelManager manager);

    @Nullable
    BlockEntity createTileEntity(BlockPos pos, BlockState state);

    void setBlock(Block block);

    @Nullable
    Block getBlock();

    boolean isFullCube(BlockState state);

    AABB getBoundingBox(BlockGetter world, BlockPos pos, BlockState state);

    @Nullable
    BlockHitResult collisionRayTrace(
            Level level,
            BlockPos pos,
            BlockState state,
            Vec3 startVec,
            Vec3 endVec);
}
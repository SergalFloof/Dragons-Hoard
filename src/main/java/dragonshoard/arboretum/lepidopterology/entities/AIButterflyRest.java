
package dragonshoard.arboretum.lepidopterology.entities;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

public class AIButterflyRest extends AIButterflyBase {

    public AIButterflyRest(EntityButterfly entity) {
        super(entity);
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (entity.getExhaustion() < EntityButterfly.EXHAUSTION_REST
                && entity.canFly()) {
            return false;
        }

        int x = (int) entity.getX();
        int y = (int) Math.floor(entity.getY());
        int z = (int) entity.getZ();

        BlockPos pos = new BlockPos(x, y, z);

        if (!canLand(pos)) {
            return false;
        }

        pos = pos.offset(0, -1, 0);

        if (entity.level().isEmptyBlock(pos)) {
            return false;
        }

        BlockState blockState = entity.level().getBlockState(pos);

        if (!blockState.getFluidState().isEmpty()) {
            return false;
        }

        if (!entity.getButterfly().isAcceptedEnvironment(
                entity.level(),
                x,
                pos.getY(),
                z
        )) {
            return false;
        }

        entity.setDestination(null);
        entity.setState(EnumButterflyState.RESTING);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (entity.getExhaustion() <= 0 && entity.canFly()) {
            return false;
        }

        return !entity.isInWater();
    }

    @Override
    public void start() {
    }

    @Override
    public void stop() {
    }

    @Override
    public void tick() {
        entity.changeExhaustion(-1);
    }

    private boolean canLand(BlockPos pos) {
        if (!entity.level().hasChunkAt(pos)) {
            return false;
        }

        BlockState blockState = entity.level().getBlockState(pos);

        if (!blockState.getCollisionShape(entity.level(), pos).isEmpty()) {
            return false;
        }

        if (isPlant(blockState)) {
            return true;
        }

        BlockPos belowPos = pos.below();
        BlockState blockStateBelow = entity.level().getBlockState(belowPos);
        Block blockBelow = blockStateBelow.getBlock();

        return isRest(blockBelow)
                || blockStateBelow.is(net.minecraft.tags.BlockTags.LEAVES);
    }

    private static boolean isRest(Block block) {
        return block instanceof FenceBlock
                || block instanceof WallBlock
                || block instanceof IronBarsBlock;
    }

    private static boolean isPlant(BlockState blockState) {
        Block block = blockState.getBlock();

        return block instanceof FlowerBlock
                || block instanceof BushBlock;
    }
}

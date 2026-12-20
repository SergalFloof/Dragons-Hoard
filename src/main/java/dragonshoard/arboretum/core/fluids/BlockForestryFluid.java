
package dragonshoard.arboretum.core.fluids;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.AABB;

public class BlockForestryFluid extends LiquidBlock {

	private final boolean flammable;
	private final int flammability;

	@Nullable
	private final FluidType fluidDefinition;

    public BlockForestryFluid(
            Supplier<? extends FlowingFluid> fluid,
            BlockBehaviour.Properties properties,
            boolean flammable,
            int flammability) {

        super(fluid, properties);

        this.flammable = flammable;
        this.flammability = flammability;
        this.fluidDefinition = null;
    }

    public BlockForestryFluid(
            Supplier<? extends FlowingFluid> fluid,
            BlockBehaviour.Properties properties,
            FluidType fluidDefinition) {

        super(fluid, properties);

        this.fluidDefinition = fluidDefinition;
        this.flammable = fluidDefinition.isFlammable();
        this.flammability = fluidDefinition.getFlammability();
    }

    public boolean isForestryFlammable() {
        return flammable;
    }

    public int getForestryFlammability() {
        return flammability;
    }

    @Nullable
    public FluidType getFluidDefinition() {
        return fluidDefinition;
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {

        return flammable ? 30 : 0;
    }

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {

        return flammability;
    }

    @Override
    public boolean isFlammable(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {

        return flammable;
    }

    @Override
    public boolean isFireSource(
            BlockState state,
            LevelReader level,
            BlockPos pos,
            Direction direction) {

        return flammable && flammability == 0;
    }

    @Override
    public void animateTick(
            BlockState state,
            Level level,
            BlockPos pos,
            RandomSource random) {

        super.animateTick(state, level, pos, random);

        if (fluidDefinition != null
                && fluidDefinition.getParticleColor().getAlpha() > 0
                && random.nextInt(10) == 0) {

            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();

            level.addParticle(
                    ParticleTypes.SMOKE,
                    x, y, z,
                    0.0D, 0.0D, 0.0D
            );
        }
    }

    @Override
    public void randomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        super.randomTick(state, level, pos, random);

        if (!flammable || flammability <= 0) {
            return;
        }

        if (random.nextInt(100) >= flammability) {
            return;
        }

        if (!isNearFire(level, pos)) {
            return;
        }

        BlockPos above = pos.above();

        if (level.isEmptyBlock(above)) {

            level.setBlockAndUpdate(
                    above,
                    Blocks.FIRE.defaultBlockState()
            );

            float explosionStrength = 4.0F * flammability / 300.0F;

            if (explosionStrength > 1.0F) {
                level.explode(
                        null,
                        pos.getX() + 0.5D,
                        pos.getY() + 0.5D,
                        pos.getZ() + 0.5D,
                        explosionStrength,
                        Level.ExplosionInteraction.BLOCK
                );
            }
        }
    }

    private static boolean isNearFire(BlockGetter level, BlockPos pos) {

        AABB bounds = new AABB(pos).inflate(1.0D);

        for (BlockPos checkPos : BlockPos.betweenClosed(
                (int) bounds.minX,
                (int) bounds.minY,
                (int) bounds.minZ,
                (int) bounds.maxX,
                (int) bounds.maxY,
                (int) bounds.maxZ)) {

            if (level.getBlockState(checkPos).is(Blocks.FIRE)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighborPos,
            boolean movedByPiston) {

        super.neighborChanged(
                state, level, pos, neighborBlock, neighborPos, movedByPiston
        );
    }
}

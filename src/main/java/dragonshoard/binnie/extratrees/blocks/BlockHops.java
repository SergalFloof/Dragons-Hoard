
package dragonshoard.binnie.extratrees.blocks;

import dragonshoard.binnie.extratrees.modules.ModuleCore;

import java.util.List;
import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.server.level.ServerLevel;

import net.minecraftforge.common.IPlantable;

public class BlockHops extends CropBlock {

    public static final EnumProperty<HopsHalf> HALF =
            EnumProperty.create("half", HopsHalf.class);

    public BlockHops() {
        super(BlockBehaviour.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP));

        registerDefaultState(defaultBlockState()
                .setValue(getAgeProperty(), 0)
                .setValue(HALF, HopsHalf.DOWN));
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF);
    }

    /**
     * Both halves use a full-block outline, matching the original crop.
     */
    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return Shapes.block();
    }

    /**
     * The lower half requires valid crop-supporting soil.
     * The upper half requires the lower half directly beneath it.
     */
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) == HopsHalf.UP) {
            BlockState below = level.getBlockState(pos.below());

            return below.is(this)
                    && below.getValue(HALF) == HopsHalf.DOWN;
        }

        if (!(ModuleCore.itemHops instanceof IPlantable plantable)) {
            return false;
        }

        BlockPos soilPos = pos.below();
        BlockState soil = level.getBlockState(soilPos);

        return soil.canSustainPlant(
                level,
                soilPos,
                Direction.UP,
                plantable
        );
    }

    /**
     * Remove the opposite half when either half is broken.
     * Also remove the lower half if its supporting soil is lost.
     */
    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            net.minecraft.world.level.LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {

        if (state.getValue(HALF) == HopsHalf.DOWN) {
            if (direction == Direction.UP
                    && (!neighborState.is(this)
                    || neighborState.getValue(HALF) != HopsHalf.UP)) {
                return Blocks.AIR.defaultBlockState();
            }

            if (direction == Direction.DOWN
                    && !canSurvive(state, level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
        } else if (direction == Direction.DOWN
                && (!neighborState.is(this)
                || neighborState.getValue(HALF) != HopsHalf.DOWN)) {
            return Blocks.AIR.defaultBlockState();
        }

        return super.updateShape(
                state,
                direction,
                neighborState,
                level,
                pos,
                neighborPos
        );
    }

    /**
     * Only the lower half performs normal crop growth.
     */
    @Override
    public void randomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        if (state.getValue(HALF) != HopsHalf.DOWN) {
            return;
        }

        super.randomTick(state, level, pos, random);
        synchronizeUpperHalf(level, pos);
    }

    /**
     * Hops receives half the normal crop bonemeal increase.
     */
    @Override
    protected int getBonemealAgeIncrease(Level level) {
        return super.getBonemealAgeIncrease(level) / 2;
    }

    /**
     * Bonemeal can be applied to either half, but growth is performed
     * on the lower half.
     */
    @Override
    public boolean isValidBonemealTarget(
            LevelReader level,
            BlockPos pos,
            BlockState state,
            boolean isClient) {

        BlockPos lowerPos = state.getValue(HALF) == HopsHalf.UP
                ? pos.below()
                : pos;

        BlockState lower = level.getBlockState(lowerPos);

        return lower.is(this)
                && lower.getValue(HALF) == HopsHalf.DOWN
                && super.isValidBonemealTarget(
                        level,
                        lowerPos,
                        lower,
                        isClient
                );
    }

    @Override
    public void performBonemeal(
            ServerLevel level,
            RandomSource random,
            BlockPos pos,
            BlockState state) {

        BlockPos lowerPos = state.getValue(HALF) == HopsHalf.UP
                ? pos.below()
                : pos;

        BlockState lower = level.getBlockState(lowerPos);

        if (!lower.is(this)
                || lower.getValue(HALF) != HopsHalf.DOWN) {
            return;
        }

        super.performBonemeal(level, random, lowerPos, lower);
        synchronizeUpperHalf(level, lowerPos);
    }

    /**
     * Keep the upper half's age synchronized with the lower half.
     */
    private void synchronizeUpperHalf(Level level, BlockPos lowerPos) {
        BlockState lower = level.getBlockState(lowerPos);
        BlockPos upperPos = lowerPos.above();
        BlockState upper = level.getBlockState(upperPos);

        if (lower.is(this)
                && upper.is(this)
                && upper.getValue(HALF) == HopsHalf.UP) {

            int age = lower.getValue(getAgeProperty());

            if (upper.getValue(getAgeProperty()) != age) {
                level.setBlock(
                        upperPos,
                        upper.setValue(getAgeProperty(), age),
                        Block.UPDATE_CLIENTS
                );
            }
        }
    }

    /**
     * Harvesting either half harvests the lower crop and resets both
     * halves to age zero.
     */
    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {

        if (state.getValue(getAgeProperty()) < getMaxAge()) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            BlockPos lowerPos = state.getValue(HALF) == HopsHalf.UP
                    ? pos.below()
                    : pos;

            BlockState lower = level.getBlockState(lowerPos);
            BlockPos upperPos = lowerPos.above();
            BlockState upper = level.getBlockState(upperPos);

            if (lower.is(this)) {
                Block.dropResources(lower, level, lowerPos);

                level.setBlock(
                        lowerPos,
                        lower.setValue(getAgeProperty(), 0),
                        Block.UPDATE_CLIENTS
                );

                if (upper.is(this)
                        && upper.getValue(HALF) == HopsHalf.UP) {
                    level.setBlock(
                            upperPos,
                            upper.setValue(getAgeProperty(), 0),
                            Block.UPDATE_CLIENTS
                    );
                }
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * The upper half never drops anything by itself.
     */
    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            net.minecraft.world.level.storage.loot.LootParams.Builder builder) {

        if (state.getValue(HALF) == HopsHalf.UP) {
            return List.of();
        }

        return super.getDrops(state, builder);
    }

    /**
     * Breaking the lower half removes the upper half without drops.
     * Breaking the upper half destroys the lower half normally.
     */
    @Override
    public void playerWillDestroy(
            Level level,
            BlockPos pos,
            BlockState state,
            Player player) {

        BlockPos otherPos = state.getValue(HALF) == HopsHalf.UP
                ? pos.below()
                : pos.above();

        BlockState other = level.getBlockState(otherPos);

        if (other.is(this)) {
            if (state.getValue(HALF) == HopsHalf.UP) {
                level.destroyBlock(otherPos, !player.isCreative());
            } else {
                level.setBlock(
                        otherPos,
                        Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_ALL
                );
            }
        }

        super.playerWillDestroy(level, pos, state, player);
    }

    /**
     * The lower half represents the hops item in pick-block.
     */
    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            BlockHitResult hit,
            BlockGetter level,
            BlockPos pos,
            Player player) {
        return new ItemStack(ModuleCore.itemHops);
    }

    /**
     * Place both halves together.
     */
    public void placeAt(Level level, BlockPos lowerPos, int flags) {
        level.setBlock(
                lowerPos,
                defaultBlockState().setValue(HALF, HopsHalf.DOWN),
                flags
        );

        level.setBlock(
                lowerPos.above(),
                defaultBlockState().setValue(HALF, HopsHalf.UP),
                flags
        );
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModuleCore.itemHops;
    }

    public enum HopsHalf implements net.minecraft.util.StringRepresentable {
        UP,
        DOWN;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ENGLISH);
        }
    }
}

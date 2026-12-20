package dragonshoard.arboretum.arboriculture.blocks;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.IWoodType;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;
import dragonshoard.arboretum.arboriculture.IWoodTyped;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public abstract class BlockForestryLog<T extends Enum<T> & IWoodType>
        extends RotatedPillarBlock implements IWoodTyped {

    protected static final int VARIANTS_PER_BLOCK = 4;

    private final boolean fireproof;
    private final int blockNumber;
    private final T fixedWoodType;

    protected BlockForestryLog(boolean fireproof, int blockNumber) {
        super(createProperties());

        this.fireproof = fireproof;
        this.blockNumber = blockNumber;
        this.fixedWoodType = null;

        PropertyWoodType<T> variant = getVariant();
        registerDefaultState(defaultBlockState()
                .setValue(variant, variant.getFirstType())
                .setValue(AXIS, Direction.Axis.Y));
    }

    protected BlockForestryLog(boolean fireproof, T woodType) {
        super(createProperties());

        this.fireproof = fireproof;
        this.blockNumber = -1;
        this.fixedWoodType = woodType;

        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y));
    }

    private static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.of()
                .strength(2.0F)
                .requiresCorrectToolForDrops()
                .mapColor(net.minecraft.world.level.material.MapColor.WOOD)
                .sound(net.minecraft.world.level.block.SoundType.WOOD);
    }


    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return Collections.singletonList(new ItemStack(this));
    }

    @Override
    public final WoodBlockKind getBlockKind() {
        return WoodBlockKind.LOG;
    }

    @Override
    public final boolean isFireproof() {
        return fireproof;
    }

    public final int getBlockNumber() {
        return blockNumber;
    }

    protected final boolean hasFixedWoodType() {
        return fixedWoodType != null;
    }

    protected final T getFixedWoodType() {
        return fixedWoodType;
    }

    public abstract PropertyWoodType<T> getVariant();

    @Override
    public abstract T getWoodType(int meta);

    @Override
    public final Collection<T> getWoodTypes() {
        return fixedWoodType == null
                ? getVariant().getAllowedValues()
                : Collections.singleton(fixedWoodType);
    }

    public final T getWoodType(BlockState state) {
        return fixedWoodType == null
                ? state.getValue(getVariant())
                : fixedWoodType;
    }

    @Override
    protected final void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        PropertyWoodType<T> variant = getVariant();
        if (variant != null) {
            builder.add(variant);
        }
        builder.add(AXIS);
    }

    @Override
    public final int getFireSpreadSpeed(
            BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (fireproof) {
            return 0;
        }
        if (direction == Direction.DOWN) {
            return 20;
        } else if (direction != Direction.UP) {
            return 10;
        }
        return 5;
    }

    @Override
    public final int getFlammability(
            BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return fireproof ? 0 : 5;
    }
    
    @Override
    public void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean isMoving) {

        if (!state.is(newState.getBlock())
                && level instanceof ServerLevel serverLevel) {

            BlockPos min = pos.offset(-5, -5, -5);
            BlockPos max = pos.offset(5, 5, 5);

            if (serverLevel.hasChunksAt(min, max)) {
                BlockPos.betweenClosedStream(
                        pos.offset(-4, -4, -4),
                        pos.offset(4, 4, 4)
                ).forEach(leafPos -> {
                    BlockState leafState =
                            serverLevel.getBlockState(leafPos);

                    if (leafState.getBlock() instanceof BlockAbstractLeaves
                            && leafState.hasProperty(
                                    BlockAbstractLeaves.CHECK_DECAY)) {

                        serverLevel.setBlock(
                                leafPos,
                                leafState.setValue(
                                        BlockAbstractLeaves.CHECK_DECAY, true),
                                Block.UPDATE_ALL
                        );
                    }
                });
            }
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }
}

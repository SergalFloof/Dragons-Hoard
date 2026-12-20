
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.Collection;

import dragonshoard.arboretum.api.arboriculture.IWoodType;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;
import dragonshoard.arboretum.arboriculture.IWoodTyped;
import dragonshoard.arboretum.decor.IBlockFence;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;

public abstract class BlockForestryFence<T extends Enum<T> & IWoodType>
        extends FenceBlock implements IWoodTyped, IBlockFence {

    protected static final int VARIANTS_PER_BLOCK = 16;

    private final boolean fireproof;
    private final int blockNumber;
    private final T fixedWoodType;

    protected BlockForestryFence(boolean fireproof, int blockNumber) {
        this(fireproof, blockNumber, null);
    }

    protected BlockForestryFence(boolean fireproof, int blockNumber, T fixedWoodType) {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                .strength(2.0F, 5.0F).sound(SoundType.WOOD));
        this.fireproof = fireproof;
        this.blockNumber = blockNumber;
        this.fixedWoodType = fixedWoodType;
        BlockState state = defaultBlockState();
        PropertyWoodType<T> variant = getVariant();
        if (variant != null) state = state.setValue(variant, variant.getFirstType());
        registerDefaultState(state);
    }

    protected final T getFixedWoodType() { return fixedWoodType; }

    @Override
    public boolean connectsTo(BlockState state, boolean isSideSolid, Direction direction) {
        return state.getBlock() instanceof IBlockFence
                || super.connectsTo(state, isSideSolid, direction);
    }

    public abstract PropertyWoodType<T> getVariant();

    @Override
    public boolean isFireproof() {
        return fireproof;
    }

    public int getBlockNumber() {
        return blockNumber;
    }

    @Override
    public WoodBlockKind getBlockKind() {
        return WoodBlockKind.FENCE;
    }

    @Override
    public abstract T getWoodType(int meta);

    @Override
    public Collection<T> getWoodTypes() {
        return fixedWoodType == null ? getVariant().getAllowedValues()
                : java.util.Collections.singleton(fixedWoodType);
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        if (getVariant() != null) builder.add(getVariant());
    }

    @Override
    public float getDestroyProgress(
            BlockState state,
            Player player,
            BlockGetter level,
            BlockPos pos) {

        float hardness = (fixedWoodType == null
                ? state.getValue(getVariant()) : fixedWoodType).getHardness();

        if (hardness < 0.0F) {
            return 0.0F;
        }

        float destroySpeed = player.getDestroySpeed(state);

        return destroySpeed
                / hardness
                / (player.hasCorrectToolForDrops(state) ? 30.0F : 100.0F);
    }

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return fireproof ? 0 : 20;
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return fireproof ? 0 : 5;
    }
}

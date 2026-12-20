package dragonshoard.arboretum.arboriculture.blocks;

import java.util.Collection;
import java.util.Collections;

import dragonshoard.arboretum.api.arboriculture.IWoodType;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;
import dragonshoard.arboretum.arboriculture.IWoodTyped;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;

public abstract class BlockForestryPlanks<T extends Enum<T> & IWoodType>
        extends Block implements IWoodTyped {

    protected static final int VARIANTS_PER_BLOCK = 16;

    private final boolean fireproof;
    private final int blockNumber;
    private final T fixedWoodType;

    protected BlockForestryPlanks(boolean fireproof, int blockNumber) {
        super(createProperties(2.0F));

        this.fireproof = fireproof;
        this.blockNumber = blockNumber;
        this.fixedWoodType = null;

        PropertyWoodType<T> variant = getVariant();
        registerDefaultState(defaultBlockState().setValue(variant, variant.getFirstType()));
    }

    protected BlockForestryPlanks(boolean fireproof, T woodType) {
        super(createProperties(woodType.getHardness()));

        this.fireproof = fireproof;
        this.blockNumber = -1;
        this.fixedWoodType = woodType;

        // Individual wood blocks do not need a variant property.
    }

    private static BlockBehaviour.Properties createProperties(float hardness) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(hardness, hardness * 1.5F)
                .sound(SoundType.WOOD)
                .requiresCorrectToolForDrops();
    }

    @Override
    public final boolean isFireproof() {
        return fireproof;
    }

    public abstract PropertyWoodType<T> getVariant();

    @Override
    public abstract T getWoodType(int meta);

    public final int getBlockNumber() {
        return blockNumber;
    }

    protected final boolean hasFixedWoodType() {
        return fixedWoodType != null;
    }

    protected final T getFixedWoodType() {
        return fixedWoodType;
    }

    @Override
    public final WoodBlockKind getBlockKind() {
        return WoodBlockKind.PLANKS;
    }

    public final T getWoodType(BlockState state) {
        return fixedWoodType == null ? state.getValue(getVariant()) : fixedWoodType;
    }

    @Override
    public final Collection<T> getWoodTypes() {
        return fixedWoodType == null
                ? getVariant().getAllowedValues()
                : Collections.singleton(fixedWoodType);
    }

    public final int getWoodMetadata(BlockState state) {
        return fixedWoodType == null
                ? getWoodType(state).getMetadata() - blockNumber * VARIANTS_PER_BLOCK
                : 0;
    }

    @Override
    protected final void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        PropertyWoodType<T> variant = getVariant();
        if (variant != null) {
            builder.add(variant);
        }
    }

    @Override
    public final float getDestroyProgress(
            BlockState state, Player player, BlockGetter level, BlockPos pos) {
        float hardness = getWoodType(state).getHardness();
        return hardness <= 0.0F ? 0.0F
                : player.getDestroySpeed(state) / hardness
                / (player.hasCorrectToolForDrops(state) ? 30.0F : 100.0F);
    }

    @Override
    public final int getFlammability(
            BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return fireproof ? 0 : 20;
    }

    @Override
    public final int getFireSpreadSpeed(
            BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return fireproof ? 0 : 5;
    }
}

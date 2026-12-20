
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.Collection;
import java.util.List;

import dragonshoard.arboretum.api.arboriculture.IWoodType;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;
import dragonshoard.arboretum.arboriculture.IWoodTyped;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;

public abstract class BlockForestrySlab<T extends Enum<T> & IWoodType>
        extends SlabBlock implements IWoodTyped {

    protected static final int VARIANTS_PER_BLOCK = 8;

    private final boolean fireproof;
    private final int blockNumber;
    private final T fixedWoodType;

    protected BlockForestrySlab(boolean fireproof, int blockNumber) {
        this(fireproof, blockNumber, null);
    }

    protected BlockForestrySlab(boolean fireproof, int blockNumber, T fixedWoodType) {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
            .strength(2.0F, 5.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops());
        this.fireproof = fireproof;
        this.blockNumber = blockNumber;
        this.fixedWoodType = fixedWoodType;
        BlockState state = defaultBlockState()
            .setValue(TYPE, isDouble() ? SlabType.DOUBLE : SlabType.BOTTOM)
            .setValue(WATERLOGGED, false);
        PropertyWoodType<T> variant = getVariant();
        if (variant != null) state = state.setValue(variant, variant.getFirstType());
        registerDefaultState(state);
    }

    protected final T getFixedWoodType() { return fixedWoodType; }

    @Override
    public final boolean isFireproof() {
        return fireproof;
    }

    public abstract PropertyWoodType<T> getVariant();

    public abstract boolean isDouble();

    public final int getBlockNumber() {
        return blockNumber;
    }

    public abstract T getWoodType(int meta);

    public final T getWoodType(BlockState state) {
        return fixedWoodType != null ? fixedWoodType : state.getValue(getVariant());
    }

    @Override
    public final WoodBlockKind getBlockKind() {
        return WoodBlockKind.SLAB;
    }

    @Override
    public final Collection<T> getWoodTypes() {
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
    public BlockState getStateForPlacement(
            net.minecraft.world.item.context.BlockPlaceContext context) {

        if (isDouble()) {
            BlockState state = defaultBlockState()
                .setValue(TYPE, SlabType.DOUBLE)
                .setValue(WATERLOGGED, context.getLevel()
                    .getFluidState(context.getClickedPos()).getType()
                    == net.minecraft.world.level.material.Fluids.WATER);
            return fixedWoodType == null
                    ? state.setValue(getVariant(), getWoodTypeFromStack(context.getItemInHand()))
                    : state;
        }

        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }

        return fixedWoodType == null
                ? state.setValue(getVariant(), getWoodTypeFromStack(context.getItemInHand()))
                : state;
    }

    private T getWoodTypeFromStack(ItemStack stack) {
        return fixedWoodType != null ? fixedWoodType : getWoodType(stack.getDamageValue());
    }

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder) {

        ItemStack slab = TreeManager.woodAccess.getStack(
            getWoodType(state),
            getBlockKind(),
            fireproof);

        return List.of(slab.copy());
    }

    public final ItemStack getCloneItemStack(
            LevelReader level,
            BlockPos pos,
            BlockState state) {

        return TreeManager.woodAccess.getStack(
            getWoodType(state),
            getBlockKind(),
            fireproof).copy();
    }

    public final int getWoodMetadata(BlockState state) {
        return fixedWoodType != null ? 0
                : getWoodType(state).getMetadata() - blockNumber * VARIANTS_PER_BLOCK;
    }

    @Override
    public final float getDestroyProgress(
            BlockState state,
            Player player,
            BlockGetter level,
            BlockPos pos) {

        float hardness = getWoodType(state).getHardness();

        if (hardness <= 0.0F) {
            return 0.0F;
        }

        return player.getDestroySpeed(state) / hardness
            / (player.hasCorrectToolForDrops(state) ? 30.0F : 100.0F);
    }

    @Override
    public final int getFlammability(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {

        return fireproof ? 0 : 20;
    }

    @Override
    public final int getFireSpreadSpeed(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {

        return fireproof ? 0 : 5;
    }
}

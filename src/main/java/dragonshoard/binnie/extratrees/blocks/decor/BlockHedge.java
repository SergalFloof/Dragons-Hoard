
package dragonshoard.binnie.extratrees.blocks.decor;

import dragonshoard.forestry.api.arboriculture.EnumLeafType;
import dragonshoard.forestry.arboriculture.ModuleArboriculture;
import dragonshoard.forestry.core.blocks.IColoredBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathComputationType;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class BlockHedge extends FenceBlock implements IBlockFence, IColoredBlock {

    public static final IntegerProperty VARIANT =
            IntegerProperty.create("variant", 0, 15);

    public BlockHedge() {
        super(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.PLANT)
                        .strength(0.2F)
                        .noOcclusion()
        );

        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(NORTH, false)
                        .setValue(EAST, false)
                        .setValue(SOUTH, false)
                        .setValue(WEST, false)
                        .setValue(VARIANT, 0)
        );
    }

    @Override
    protected void createBlockStateDefinition(
            net.minecraft.world.level.block.state.StateDefinition.Builder<
                    net.minecraft.world.level.block.Block,
                    BlockState
            > builder
    ) {
        super.createBlockStateDefinition(builder);
        builder.add(VARIANT);
    }

    @OnlyIn(Dist.CLIENT)
    public static int getColor(int meta) {
        EnumLeafType type = EnumLeafType.values()[meta % 6];

        if (type == EnumLeafType.CONIFERS) {
            return FoliageColor.getEvergreenColor();
        }

        return FoliageColor.get(0.5D, 1.0D);
    }

    @Override
    public boolean connectsTo(
            BlockState state,
            boolean isSideSolid,
            Direction direction
    ) {
        if (state.is(this)) {
            return true;
        }

        if (state.is(BlockTags.LEAVES)) {
            return true;
        }

        if (ModuleArboriculture.validFences.contains(state.getBlock())) {
            return true;
        }

        if (state.getBlock() instanceof IBlockFence) {
            return true;
        }

        if (state.getBlock() instanceof FenceBlock
                || state.getBlock() instanceof FenceGateBlock) {
            return true;
        }

        if (state.is(Blocks.MELON)
                || state.is(Blocks.PUMPKIN)
                || state.is(Blocks.CARVED_PUMPKIN)
                || state.is(Blocks.JACK_O_LANTERN)) {
            return false;
        }

        return isSideSolid;
    }

    @Override
    public boolean isPathfindable(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            PathComputationType type
    ) {
        return false;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public int colorMultiplier(
            BlockState state,
            @Nullable BlockAndTintGetter world,
            @Nullable BlockPos pos,
            int tintIndex
    ) {
        return getColor(state.getValue(VARIANT));
    }
}

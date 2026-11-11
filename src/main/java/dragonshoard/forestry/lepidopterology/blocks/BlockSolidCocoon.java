
package dragonshoard.forestry.lepidopterology.blocks;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.lepidopterology.genetics.alleles.AlleleButterflyCocoon;
import dragonshoard.forestry.lepidopterology.genetics.alleles.ButterflyAlleles;
import dragonshoard.forestry.lepidopterology.tiles.TileCocoon;

public class BlockSolidCocoon extends Block implements EntityBlock, IItemModelRegister {

    private static final PropertyCocoon COCOON =
            AlleleButterflyCocoon.COCOON;

    private final Supplier<BlockEntityType<TileCocoon>> tileType;

    public BlockSolidCocoon(
            Supplier<BlockEntityType<TileCocoon>> tileType) {

        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .strength(0.5F)
                .sound(SoundType.GRAVEL)
                .noOcclusion()
                .randomTicks());

        this.tileType = tileType;

        registerDefaultState(defaultBlockState()
                .setValue(COCOON, ButterflyAlleles.cocoonDefault)
                .setValue(AlleleButterflyCocoon.AGE, 0));
    }

    /* BLOCK ENTITY */

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileCocoon(
                tileType.get(),
                pos,
                state,
                true
        );
    }

    /* BLOCK STATES */

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COCOON, AlleleButterflyCocoon.AGE);
    }

    /* SHAPES */

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return BlockCocoon.BOUNDING_BOX;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return BlockCocoon.BOUNDING_BOX;
    }

    /* HARVESTING */

    @Override
    public void playerWillDestroy(
            Level level,
            BlockPos pos,
            BlockState state,
            Player player) {

        if (!level.isClientSide && player.hasCorrectToolForDrops(state)) {
            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof TileCocoon cocoon) {
                for (ItemStack stack : cocoon.getCocoonDrops()) {
                    if (!stack.isEmpty()) {
                        popResource(level, pos, stack);
                    }
                }
            }
        }

        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder) {
        return List.of();
    }

    /* NEIGHBOR UPDATES */

    @Override
    public void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighborPos,
            boolean movedByPiston) {

        super.neighborChanged(
                state,
                level,
                pos,
                neighborBlock,
                neighborPos,
                movedByPiston
        );

        if (level.isEmptyBlock(pos.above())) {
            level.removeBlock(pos, false);
        }
    }

    /* MODELS */

    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0, "cocoon_late");
    }
}

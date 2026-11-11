
package dragonshoard.forestry.lepidopterology.blocks;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.EnumFlutterType;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.lepidopterology.genetics.alleles.AlleleButterflyCocoon;
import dragonshoard.forestry.lepidopterology.items.ItemButterflyGE;
import dragonshoard.forestry.lepidopterology.tiles.TileCocoon;

public class BlockCocoon extends Block implements EntityBlock, IItemModelRegister {

    public static final VoxelShape BOUNDING_BOX =
            Block.box(5.0D, 5.0D, 5.0D, 11.0D, 16.0D, 11.0D);

    private static final PropertyCocoon COCOON =
            AlleleButterflyCocoon.COCOON;

    private final Supplier<BlockEntityType<TileCocoon>> tileType;

    public BlockCocoon(
            Supplier<BlockEntityType<TileCocoon>> tileType) {

        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .strength(0.2F)
                .sound(SoundType.WOOL)
                .noOcclusion()
                .randomTicks());

        this.tileType = tileType;

        registerDefaultState(defaultBlockState()
                .setValue(COCOON, dragonshoard.forestry.lepidopterology.genetics.alleles.ButterflyAlleles.cocoonDefault)
                .setValue(AlleleButterflyCocoon.AGE, 0));
    }

    /* BLOCK ENTITY */

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileCocoon(tileType.get(), pos, state);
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
        return BOUNDING_BOX;
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context) {
        return BOUNDING_BOX;
    }

    /* RANDOM TICKING */

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        TileCocoon cocoon = TileUtil.getTile(level, pos, TileCocoon.class);

        if (cocoon == null || cocoon.isRemoved()) {
            return;
        }

        cocoon.onBlockTick();

        if (cocoon.isRemoved()) {
            return;
        }

        BlockState updatedState = level.getBlockState(pos);

        if (updatedState.getBlock() != this) {
            return;
        }

        updatedState = updatedState
                .setValue(COCOON, cocoon.getCaterpillar()
                        .getGenome().getCocoon())
                .setValue(AlleleButterflyCocoon.AGE, cocoon.getAge());

        if (updatedState != state) {
            level.setBlock(pos, updatedState, Block.UPDATE_CLIENTS);
        }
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

    /* DROPS AND PICK BLOCK */

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
        return List.of();
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            HitResult target,
            BlockGetter level,
            BlockPos pos,
            Player player) {

        TileCocoon cocoon = TileUtil.getTile(level, pos, TileCocoon.class);

        if (cocoon == null) {
            return ItemStack.EMPTY;
        }

        IButterfly caterpillar = cocoon.getCaterpillar();

        ItemStack stack = ButterflyManager.butterflyRoot.getMemberStack(
                caterpillar,
                EnumFlutterType.COCOON
        );

        if (!stack.isEmpty()) {
            ItemButterflyGE.setAge(stack, cocoon.getAge());
        }

        return stack;
    }

    /* MODELS */

    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0, "cocoon_late");
    }
}

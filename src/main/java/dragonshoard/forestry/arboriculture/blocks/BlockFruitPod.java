
package dragonshoard.forestry.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.HitResult;

import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.arboriculture.genetics.alleles.AlleleFruits;
import dragonshoard.forestry.arboriculture.tiles.TileFruitPod;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.BlockUtil;
import dragonshoard.forestry.registration.BlockEntityRegistration;

public class BlockFruitPod extends CocoaBlock implements EntityBlock, BonemealableBlock {

    public static List<BlockFruitPod> create() {
        List<BlockFruitPod> blocks = new ArrayList<>();

        for (IAlleleFruit fruit : AlleleFruits.getFruitAllelesWithModels()) {
            blocks.add(new BlockFruitPod(fruit));
        }

        return blocks;
    }

    private final IAlleleFruit fruit;

    private BlockFruitPod(IAlleleFruit fruit) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .strength(0.2F)
                .sound(SoundType.WOOD)
                .randomTicks());

        this.fruit = fruit;
    }

    public IAlleleFruit getFruit() {
        return fruit;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileFruitPod(
                BlockEntityRegistration.FRUIT_POD.get(),
                pos,
                state
        );
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            HitResult target,
            BlockGetter level,
            BlockPos pos,
            Player player) {

        TileFruitPod tile = TileUtil.getTile(level, pos, TileFruitPod.class);

        if (tile == null) {
            return ItemStack.EMPTY;
        }

        return tile.getPickBlock();
    }

    @Override
    public void randomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);

        if (!BlockUtil.isValidPodLocation(level, pos, facing)) {
            Block.dropResources(state, level, pos, level.getBlockEntity(pos));
            level.removeBlock(pos, false);
            return;
        }

        TileFruitPod tile = TileUtil.getTile(level, pos, TileFruitPod.class);

        if (tile != null) {
            tile.onBlockTick(level, pos, state, random);
        }
    }

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder) {

        // Fruit drops are handled by the block entity when the pod is broken.
        return List.of();
    }

    @Override
    public void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean isMoving) {

        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            TileFruitPod tile = TileUtil.getTile(level, pos, TileFruitPod.class);

            if (tile != null) {
                for (ItemStack drop : tile.getDrops()) {
                    if (!drop.isEmpty()) {
                        popResource(level, pos, drop);
                    }
                }
            }
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public boolean canSurvive(
            BlockState state,
            LevelReader level,
            BlockPos pos) {

        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);

        if (level instanceof Level actualLevel) {
            return BlockUtil.isValidPodLocation(actualLevel, pos, facing);
        }

        BlockPos supportPos = pos.relative(facing);

        return level.getBlockState(supportPos)
                .is(net.minecraft.tags.BlockTags.JUNGLE_LOGS);
    }

    @Override
    public boolean isValidBonemealTarget(
            LevelReader level,
            BlockPos pos,
            BlockState state,
            boolean isClient) {

        TileFruitPod tile = TileUtil.getTile(level, pos, TileFruitPod.class);
        return tile != null && tile.canMature();
    }

    @Override
    public boolean isBonemealSuccess(
            Level level,
            RandomSource random,
            BlockPos pos,
            BlockState state) {

        return true;
    }

    @Override
    public void performBonemeal(
            ServerLevel level,
            RandomSource random,
            BlockPos pos,
            BlockState state) {

        TileFruitPod tile = TileUtil.getTile(level, pos, TileFruitPod.class);

        if (tile != null) {
            tile.addRipeness(0.5F);
        }
    }
    
    public static BlockFruitPod create(IAlleleFruit fruit) {
        return new BlockFruitPod(fruit);
    }
}

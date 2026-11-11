package dragonshoard.forestry.core.blocks;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.PlantType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;

public class BlockHumus extends Block implements IItemModelRegister {

    private static final int DEGRADE_DELIMITER =
            Config.humusDegradeDelimiter;

    public static final IntegerProperty DEGRADE =
            IntegerProperty.create("degrade", 0, DEGRADE_DELIMITER);

    public BlockHumus() {
        super(BlockBehaviour.Properties.of()
                .strength(0.5F)
                .sound(SoundType.GRAVEL)
                .randomTicks());

        registerDefaultState(
                stateDefinition.any().setValue(DEGRADE, 0)
        );
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DEGRADE);
    }

    /**
     * Randomly degrades humus when a tree or sapling is growing nearby.
     */
    @Override
    public void randomTick(
            BlockState state,
            net.minecraft.server.level.ServerLevel level,
            BlockPos pos,
            RandomSource random) {

        if (random.nextInt(140) != 0) {
            return;
        }

        if (isEnrooted(level, pos)) {
            degradeSoil(level, pos);
        }
    }

    /**
     * Checks the 3x3 area one block above the humus for logs or
     * growable blocks.
     */
    private static boolean isEnrooted(LevelReader level, BlockPos pos) {

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {

                if (x == 0 && z == 0) {
                    continue;
                }

                BlockPos checkPos = pos.offset(x, 1, z);
                BlockState state = level.getBlockState(checkPos);

                if (state.is(BlockTags.LOGS)
                        || state.getBlock() instanceof BonemealableBlock) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Advances the degradation level. Fully degraded humus becomes sand.
     */
    private static void degradeSoil(Level level, BlockPos pos) {

        BlockState state = level.getBlockState(pos);
        int degrade = state.getValue(DEGRADE) + 1;

        if (degrade >= DEGRADE_DELIMITER) {
            level.setBlock(
                    pos,
                    net.minecraft.world.level.block.Blocks.SAND.defaultBlockState(),
                    Constants.FLAG_BLOCK_SYNC
            );
        } else {
            level.setBlock(
                    pos,
                    state.setValue(DEGRADE, degrade),
                    Constants.FLAG_BLOCK_SYNC
            );
        }
    }

    /**
     * Humus always drops dirt, regardless of its degradation level.
     */
    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder) {
        return List.of(new ItemStack(Items.DIRT));
    }

    /**
     * Humus supports crops and plains-type plants.
     */
    @Override
    public boolean canSustainPlant(
            BlockState state,
            BlockGetter world,
            BlockPos pos,
            Direction direction,
            IPlantable plantable) {

        PlantType plantType = plantable.getPlantType(
                (LevelReader) world,
                pos
        );

        return plantType == PlantType.CROP
                || plantType == PlantType.PLAINS;
    }

    /**
     * Register the humus item model.
     *
     * Degradation is a placed-block state and is not item metadata.
     */
    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0, "soil/humus");
    }
}

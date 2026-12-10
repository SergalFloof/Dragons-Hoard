package dragonshoard.forestry.botany.blocks;


import dragonshoard.forestry.api.botany.gardening.EnumSoilType;
import dragonshoard.forestry.api.botany.gardening.IBlockSoil;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.botany.core.BotanyCore;
import dragonshoard.forestry.core.config.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public class BlockPlant extends BushBlock implements IItemModelRegister {

    public static final EnumProperty<PlantType> PLANT_TYPE =
        EnumProperty.create("plant_type", PlantType.class);

    public BlockPlant() {
        super(BlockBehaviour.Properties.of()
            .noCollission()
            .instabreak()
            .sound(SoundType.GRASS)
            .randomTicks()
            .offsetType(BlockBehaviour.OffsetType.XZ)
        );

        registerDefaultState(
            stateDefinition.any().setValue(PLANT_TYPE, PlantType.WEEDS)
        );
    }

    public static boolean isWeed(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);

        if (!(state.getBlock() instanceof BlockPlant)) {
            return false;
        }

        return state.getValue(PLANT_TYPE).isWeed();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        for (int i = 0; i < PlantType.values().length; i++) {
            PlantType type = PlantType.values()[i];
            manager.registerItemModel(
                    item,
                    i,
                    Constants.BOTANY_MOD_ID,
                    type.getSerializedName()
            );
        }
    }

    @Override
    protected void createBlockStateDefinition(
        StateDefinition.Builder<Block, BlockState> builder
    ) {
        builder.add(PLANT_TYPE);
    }

    @Override
    protected boolean mayPlaceOn(
        BlockState state,
        BlockGetter level,
        BlockPos pos
    ) {
        return BotanyCore.getGardening().isSoil(state.getBlock())
            || super.mayPlaceOn(state, level, pos);
    }

    @Override
    public List<ItemStack> getDrops(
        BlockState state,
        LootParams.Builder builder
    ) {
        return List.of();
    }

    @Override
    public void randomTick(
        BlockState state,
        ServerLevel level,
        BlockPos pos,
        RandomSource random
    ) {
        PlantType type = state.getValue(PLANT_TYPE);

        if (random.nextInt(4) == 0) {
            if (type == PlantType.WEEDS) {
                level.setBlock(
                    pos,
                    state.setValue(PLANT_TYPE, PlantType.WEEDS_LONG),
                    2
                );
            } else if (type == PlantType.WEEDS_LONG) {
                level.setBlock(
                    pos,
                    state.setValue(PLANT_TYPE, PlantType.WEEDS_VERY_LONG),
                    2
                );
            } else if (type == PlantType.DEAD_FLOWER) {
                level.setBlock(
                    pos,
                    state.setValue(PLANT_TYPE, PlantType.DECAYING_FLOWER),
                    2
                );
            } else if (type == PlantType.DECAYING_FLOWER) {
                level.removeBlock(pos, false);
                return;
            }
        }

        if (random.nextInt(6) == 0) {
            if (type == PlantType.WEEDS) {
                level.removeBlock(pos, false);
            } else if (type == PlantType.WEEDS_LONG) {
                level.setBlock(
                    pos,
                    state.setValue(PLANT_TYPE, PlantType.WEEDS),
                    2
                );
            } else if (type == PlantType.WEEDS_VERY_LONG) {
                level.setBlock(
                    pos,
                    state.setValue(PLANT_TYPE, PlantType.WEEDS_LONG),
                    2
                );
            }
        }

        BlockPos soilPos = pos.below();
        Block soilBlock = level.getBlockState(soilPos).getBlock();

        if (!(soilBlock instanceof IBlockSoil soil)) {
            return;
        }

        if (random.nextInt(3) != 0) {
            return;
        }

        if (type.isWeed()) {
            if (!soil.degrade(level, soilPos, EnumSoilType.LOAM)) {
                soil.degrade(level, soilPos, EnumSoilType.SOIL);
            }
        } else if (
            type == PlantType.DECAYING_FLOWER
                && !soil.fertilise(level, soilPos, EnumSoilType.LOAM)
        ) {
            soil.fertilise(level, soilPos, EnumSoilType.FLOWERBED);
        }
    }

   
}

package dragonshoard.arboretum.botany;


import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.botany.gardening.EnumAcidity;
import dragonshoard.arboretum.api.botany.gardening.EnumFertiliserType;
import dragonshoard.arboretum.api.botany.gardening.EnumMoisture;
import dragonshoard.arboretum.api.botany.gardening.EnumSoilType;
import dragonshoard.arboretum.api.botany.gardening.IBlockSoil;
import dragonshoard.arboretum.api.botany.gardening.IGardeningManager;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerGenome;
import dragonshoard.arboretum.api.climate.ClimateManager;
import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.botany.blocks.BlockPlant;
import dragonshoard.arboretum.botany.blocks.BlockSoil;
import dragonshoard.arboretum.botany.modules.ModuleGardening;
import dragonshoard.arboretum.core.utils.OreDictUtil;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class GardeningManager implements IGardeningManager {

    private final Map<EnumFertiliserType, Map<ItemStack, Integer>> fertilisers =
            new LinkedHashMap<>();

    public GardeningManager() {
        for (EnumFertiliserType type : EnumFertiliserType.values()) {
            fertilisers.put(type, new LinkedHashMap<>());
        }
    }

    @Override
    public boolean isSoil(Block block) {
        return block instanceof IBlockSoil;
    }

    @Override
    public boolean isSoil(Item item) {
        return item instanceof BlockItem blockItem
                && isSoil(blockItem.getBlock());
    }

    @Override
    public boolean isSoil(ItemStack item) {
        return !item.isEmpty() && isSoil(item.getItem());
    }

    @Override
    public EnumMoisture getNaturalMoisture(Level level, BlockPos pos) {
        float moisture = getBiomeMoisture(level, pos);

        for (int offsetX = -1; offsetX < 2; ++offsetX) {
            for (int offsetZ = -1; offsetZ < 2; ++offsetZ) {
                if (offsetX != 0 || offsetZ != 0) {
                    Block block = level.getBlockState(
                            pos.offset(offsetX, 0, offsetZ)
                    ).getBlock();

                    if (block == Blocks.SAND) {
                        moisture -= 1.5f;
                    } else if (block == Blocks.WATER) {
                        moisture += 1.5f;
                    }
                }
            }
        }

        if (level.isRainingAt(pos.above())) {
            moisture += 1.5f;
        }

        for (int offsetX = -1; offsetX < 2; ++offsetX) {
            for (int offsetZ = -1; offsetZ < 2; ++offsetZ) {
                if (offsetX != 0 || offsetZ != 0) {
                    Block block = level.getBlockState(
                            pos.offset(offsetX, 0, offsetZ)
                    ).getBlock();

                    if (block == Blocks.GRAVEL && moisture > 0.0f) {
                        moisture *= 0.4f;
                    }
                }
            }
        }

        return EnumMoisture.getFromValue(moisture);
    }

    @Override
    public EnumAcidity getNaturalPH(Level level, BlockPos pos) {
        float acidity = getBiomePH(level, pos);
        return EnumAcidity.getFromValue(acidity);
    }

    @Override
    public float getBiomeMoisture(Level level, BlockPos pos) {
        IClimateState info = ClimateManager.climateRoot.getBiomeState(level, pos);

        double humidity = info.getHumidity();
        double temperature = info.getTemperature();

        double moisture =
                3.2 * (humidity - 0.5)
                - 0.4 * (1.0 + temperature + 0.5 * temperature * temperature)
                + 1.1
                - 1.6 * (temperature - 0.9) * (temperature - 0.9)
                - 0.002 * (pos.getY() - 64);

        return (float) Math.abs(moisture);
    }

    @Override
    public float getBiomePH(Level level, BlockPos pos) {
        IClimateState info = ClimateManager.climateRoot.getBiomeState(level, pos);

        double humidity = info.getHumidity();
        double temperature = info.getTemperature();

        return (float) (
                -3.0 * (humidity - 0.5)
                + 0.5 * (temperature - 0.699999988079071)
                * (temperature - 0.699999988079071)
                + 0.02f * (pos.getY() - 64)
                - 0.15000000596046448
        );
    }

    @Override
    public BlockState getSoil(
            EnumSoilType soil,
            boolean weedKill,
            EnumMoisture moisture,
            EnumAcidity acidity
    ) {
        BlockState blockState = getSoilBlock(soil, weedKill).defaultBlockState();

        return blockState
                .setValue(BlockSoil.MOISTURE, moisture)
                .setValue(BlockSoil.ACIDITY, acidity);
    }

    @Override
    public void plantSoil(
            Level level,
            BlockPos pos,
            EnumSoilType soil,
            EnumMoisture moisture,
            EnumAcidity acidity
    ) {
        BlockState blockState = getSoil(soil, false, moisture, acidity);
        level.setBlock(pos, blockState, 2);
    }

    @Override
    public Map<EnumFertiliserType, Map<ItemStack, Integer>> getFertilisers() {
        return fertilisers;
    }

    @Override
    public Collection<ItemStack> getFertilisers(EnumFertiliserType type) {
        Set<ItemStack> items = fertilisers.get(type).keySet();
        return Collections.unmodifiableSet(items);
    }

    @Override
    public boolean isFertiliser(EnumFertiliserType type, ItemStack stack) {
        for (ItemStack fertiliser : getFertilisers(type)) {
            if (!fertiliser.isEmpty()
                    && ItemStack.isSameItem(fertiliser, stack)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void registerFertiliser(
            EnumFertiliserType type,
            ItemStack stack,
            int strength
    ) {
        fertilisers.get(type).put(stack, strength);
    }

    @Override
    public int getFertiliserStrength(ItemStack stack) {
        for (EnumFertiliserType type : EnumFertiliserType.values()) {
            for (Map.Entry<ItemStack, Integer> entry
                    : fertilisers.get(type).entrySet()) {

                if (ItemStack.isSameItem(entry.getKey(), stack)) {
                    return entry.getValue();
                }
            }
        }

        return 1;
    }

    @Override
    public boolean onFertiliseSoil(
            ItemStack heldItem,
            IBlockSoil soil,
            Level level,
            BlockPos pos,
            Player player
    ) {
        int fertiliserStrength = getFertiliserStrength(heldItem);

        if (isFertiliser(EnumFertiliserType.NUTRIENT, heldItem)
                && soil.getType(level, pos) != EnumSoilType.FLOWERBED) {

            EnumSoilType type = soil.getType(level, pos);
            int next = Math.min(type.ordinal() + fertiliserStrength, 2);

            if (soil.fertilise(level, pos, EnumSoilType.values()[next])) {
                if (!player.getAbilities().instabuild) {
                    heldItem.shrink(1);
                }

                return true;
            }
        }

        if (isFertiliser(EnumFertiliserType.ACID, heldItem)
                && soil.getPH(level, pos) != EnumAcidity.ACID) {

            EnumAcidity pH = soil.getPH(level, pos);
            int next = Math.max(pH.ordinal() - fertiliserStrength, 0);

            if (soil.setPH(level, pos, EnumAcidity.values()[next])) {
                if (!player.getAbilities().instabuild) {
                    heldItem.shrink(1);
                }

                return true;
            }
        }

        if (isFertiliser(EnumFertiliserType.ALKALINE, heldItem)
                && soil.getPH(level, pos) != EnumAcidity.ALKALINE) {

            EnumAcidity pH = soil.getPH(level, pos);
            int next = Math.min(pH.ordinal() + fertiliserStrength, 2);

            if (soil.setPH(level, pos, EnumAcidity.values()[next])) {
                if (!player.getAbilities().instabuild) {
                    heldItem.shrink(1);
                }

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean canTolerate(
            @Nullable IFlower flower,
            Level level,
            BlockPos pos
    ) {
        if (flower == null) {
            return false;
        }

        BlockState soil = level.getBlockState(pos.below());

        EnumAcidity acidity = soil.getValue(BlockSoil.ACIDITY);
        EnumMoisture moisture = soil.getValue(BlockSoil.MOISTURE);

        EnumTemperature temperature = EnumTemperature.getFromValue(
                level.getBiome(pos).value().getBaseTemperature()
        );

        return canTolerate(flower, acidity, moisture, temperature);
    }

    @Override
    public EnumSoilType getSoilType(Level level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        Block block = blockState.getBlock();

        if (block instanceof IBlockSoil soil) {
            return soil.getType(level, pos);
        }

        return EnumSoilType.SOIL;
    }

    @Override
    public Block getSoilBlock(EnumSoilType type, boolean weedKill) {
        switch (type) {
            case FLOWERBED:
                return weedKill
                        ? ModuleGardening.flowerbedNoWeed
                        : ModuleGardening.flowerbed;

            case LOAM:
                return weedKill
                        ? ModuleGardening.loamNoWeed
                        : ModuleGardening.loam;

            default:
                return weedKill
                        ? ModuleGardening.soilNoWeed
                        : ModuleGardening.soil;
        }
    }

    @Override
    public boolean canTolerate(
            IFlower flower,
            EnumAcidity acidity,
            EnumMoisture moisture,
            EnumTemperature temperature
    ) {
        IFlowerGenome genome = flower.getGenome();

        return genome.canTolerate(acidity)
                && genome.canTolerate(moisture)
                && genome.canTolerate(temperature);
    }

    @Override
    public boolean isWeedkiller(ItemStack heldItem) {
        return OreDictUtil.hasOreName(heldItem, "weedkiller");
    }

    @Override
    public boolean addWeedKiller(Level level, BlockPos pos) {
        BlockState oldState = level.getBlockState(pos);

        if (!(oldState.getBlock() instanceof IBlockSoil)) {
            return false;
        }

        EnumSoilType type = getSoilType(level, pos);

        BlockState newState = getSoil(
                type,
                true,
                oldState.getValue(BlockSoil.MOISTURE),
                oldState.getValue(BlockSoil.ACIDITY)
        );

        boolean done = level.setBlock(pos, newState, 2);

        if (done && BlockPlant.isWeed(level, pos.above())) {
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 2);
        }

        return done;
    }
}

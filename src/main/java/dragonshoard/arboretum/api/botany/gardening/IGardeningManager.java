
package dragonshoard.arboretum.api.botany.gardening;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.core.EnumTemperature;

import java.util.Collection;
import java.util.Map;

public interface IGardeningManager {

    default boolean isSoil(Block block) {
        return block instanceof IBlockSoil;
    }

    boolean isSoil(Item item);

    boolean isSoil(ItemStack item);

    EnumMoisture getNaturalMoisture(Level world, BlockPos pos);

    EnumAcidity getNaturalPH(Level world, BlockPos pos);

    float getBiomeMoisture(Level world, BlockPos pos);

    float getBiomePH(Level world, BlockPos pos);

    BlockState getSoil(
        EnumSoilType soil,
        boolean weedKill,
        EnumMoisture moisture,
        EnumAcidity acidity
    );

    void plantSoil(
        Level world,
        BlockPos pos,
        EnumSoilType soil,
        EnumMoisture moisture,
        EnumAcidity acidity
    );

    Collection<ItemStack> getFertilisers(EnumFertiliserType type);

    Map<EnumFertiliserType, Map<ItemStack, Integer>> getFertilisers();

    void registerFertiliser(EnumFertiliserType type, ItemStack stack, int strength);

    boolean isFertiliser(EnumFertiliserType type, ItemStack stack);

    int getFertiliserStrength(ItemStack stack);

    boolean canTolerate(@Nullable IFlower flower, Level world, BlockPos pos);

    EnumSoilType getSoilType(Level world, BlockPos pos);

    default Block getSoilBlock(EnumSoilType type) {
        return getSoilBlock(type, false);
    }

    Block getSoilBlock(EnumSoilType type, boolean weedKill);

    boolean canTolerate(
        IFlower flower,
        EnumAcidity acidity,
        EnumMoisture moisture,
        EnumTemperature temperature
    );

    boolean isWeedkiller(ItemStack heldItem);

    boolean addWeedKiller(Level world, BlockPos pos);

    boolean onFertiliseSoil(
        ItemStack heldItem,
        IBlockSoil soil,
        Level world,
        BlockPos pos,
        Player player
    );
}

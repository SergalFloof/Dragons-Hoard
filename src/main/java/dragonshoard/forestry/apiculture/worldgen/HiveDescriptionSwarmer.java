package forestry.apiculture.worldgen;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import forestry.api.apiculture.hives.IHiveDescription;
import forestry.api.apiculture.hives.IHiveGen;
import forestry.api.apiculture.hives.IHiveRegistry;
import forestry.api.core.EnumHumidity;
import forestry.api.core.EnumTemperature;
import forestry.apiculture.ModuleApiculture;
import forestry.apiculture.tiles.TileHive;
import forestry.core.tiles.TileUtil;
import forestry.registration.BlockRegistration;

public class HiveDescriptionSwarmer implements IHiveDescription {

    private final List<ItemStack> bees;

    public HiveDescriptionSwarmer(ItemStack... bees) {
        this.bees = Arrays.asList(bees);
    }

    @Override
    public IHiveGen getHiveGen() {
        return new HiveGenGround(Blocks.DIRT, Blocks.GRASS_BLOCK);
    }

    @Override
    public BlockState getBlockState() {
        return BlockRegistration.BEEHIVES.get()
                .getStateForType(IHiveRegistry.HiveType.SWARM);
    }

    @Override
    public boolean isGoodBiome(Holder<Biome> biome) {
        return true;
    }

    @Override
    public boolean isGoodHumidity(EnumHumidity humidity) {
        return true;
    }

    @Override
    public boolean isGoodTemperature(EnumTemperature temperature) {
        return true;
    }

    @Override
    public float getGenChance() {
        return 128.0F;
    }

    @Override
    public void postGen(Level level, Random random, BlockPos pos) {
        TileUtil.actOnTile(
                level,
                pos,
                TileHive.class,
                tile -> tile.setContained(bees)
        );
    }
}
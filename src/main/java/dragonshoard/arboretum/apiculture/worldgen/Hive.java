package dragonshoard.arboretum.apiculture.worldgen;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.IHiveDrop;
import dragonshoard.arboretum.api.apiculture.hives.IHiveDescription;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

public final class Hive {

    private final IHiveDescription hiveDescription;
    private final List<IHiveDrop> drops = new ArrayList<>();

    public Hive(IHiveDescription hiveDescription) {
        this.hiveDescription = hiveDescription;
    }

    public BlockState getHiveBlockState() {
        return this.hiveDescription.getBlockState();
    }

    public void addDrops(List<IHiveDrop> drops) {
        this.drops.addAll(drops);
    }

    public List<IHiveDrop> getDrops() {
        return this.drops;
    }

    public float genChance() {
        return this.hiveDescription.getGenChance();
    }

    public void postGen(Level level, Random rand, BlockPos pos) {
        this.hiveDescription.postGen(level, rand, pos);
    }

    public boolean isGoodBiome(Holder<Biome> biome) {
        return this.hiveDescription.isGoodBiome(biome);
    }

    public boolean isGoodHumidity(EnumHumidity humidity) {
        return this.hiveDescription.isGoodHumidity(humidity);
    }

    public boolean isGoodTemperature(EnumTemperature temperature) {
        return this.hiveDescription.isGoodTemperature(temperature);
    }

    public boolean isValidLocation(Level level, BlockPos pos) {
        return this.hiveDescription.getHiveGen().isValidLocation(level, pos);
    }

    public boolean canReplace(Level level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);

        return this.hiveDescription.getHiveGen()
                .canReplace(blockState, level, pos);
    }

    @Nullable
    public BlockPos getPosForHive(Level level, int x, int z) {
        return this.hiveDescription.getHiveGen()
                .getPosForHive(level, x, z);
    }

    @Override
    public String toString() {
        return this.hiveDescription + " hive";
    }
}
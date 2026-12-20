
package dragonshoard.arboretum.apiculture.items;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.apiculture.network.packets.PacketHabitatBiomePointer;
import dragonshoard.arboretum.apiculture.render.TextureHabitatLocator;
import dragonshoard.arboretum.core.utils.NetworkUtil;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public class HabitatLocatorLogic {
    private static final int MAX_CHECKS_PER_TICK = 100;
    private static final int MAX_SEARCH_RADIUS_ITERATIONS = 500;
    private static final int SPACING = 20;
    private static final int MIN_BIOME_RADIUS = 8;

    private Set<Biome> targetBiomes = new HashSet<>();
    private boolean biomeFound = false;
    private int searchRadiusIteration = 0;
    private int searchAngleIteration = 0;

    @Nullable
    private BlockPos searchCenter;

    public boolean isBiomeFound() {
        return biomeFound;
    }

    public Set<Biome> getTargetBiomes() {
        return targetBiomes;
    }

    public void startBiomeSearch(IBee bee, Player player) {
        this.targetBiomes = new HashSet<>(bee.getSuitableBiomes());
        this.searchAngleIteration = 0;
        this.searchRadiusIteration = 0;
        this.biomeFound = false;
        this.searchCenter = player.blockPosition();

        Holder<Biome> currentBiome = player.level().getBiome(searchCenter);
        removeInvalidBiomes(currentBiome, targetBiomes);

        // Reset the locator coordinates.
        if (player.level().isClientSide) {
            TextureHabitatLocator.getInstance().setTargetCoordinates(null);
        }
    }

    public void onUpdate(Level level, Entity player) {
        if (level.isClientSide) {
            return;
        }

        if (targetBiomes.isEmpty()) {
            return;
        }

        // Once found, slow down updates to conserve CPU and network data.
        if (biomeFound && level.getGameTime() % 20 != 0) {
            return;
        }

        BlockPos target = findNearestBiome(player, targetBiomes);

        if (target != null && player instanceof ServerPlayer serverPlayer) {
            NetworkUtil.sendToPlayer(
                    new PacketHabitatBiomePointer(target),
                    serverPlayer
            );
            biomeFound = true;
        }
    }

    @Nullable
    private BlockPos findNearestBiome(Entity player, Collection<Biome> biomesToSearch) {
        if (searchCenter == null) {
            return null;
        }

        Level level = player.level();
        BlockPos playerPos = player.blockPosition();

        // If we are already in a valid biome, point to the player.
        BlockPos coordinates = getChunkCoordinates(playerPos, level, biomesToSearch);
        if (coordinates != null) {
            searchAngleIteration = 0;
            searchRadiusIteration = 0;
            return playerPos;
        }

        // Search in a circular pattern, increasing the radius each iteration.
        final int radius = SPACING * (searchRadiusIteration + 1);

        double angleSpacing = 2.0 * Math.asin(SPACING / (2.0 * radius));

        // Round to the nearest evenly distributed angle.
        angleSpacing = 2.0 * Math.PI / Math.round(2.0 * Math.PI / angleSpacing);

        // Limit the number of checks performed each tick.
        for (int i = 0; i < MAX_CHECKS_PER_TICK; i++) {
            double angle = angleSpacing * searchAngleIteration;

            if (angle > 2.0 * Math.PI) {
                searchAngleIteration = 0;
                searchRadiusIteration++;

                if (searchRadiusIteration > MAX_SEARCH_RADIUS_ITERATIONS) {
                    searchAngleIteration = 0;
                    searchRadiusIteration = 0;
                    searchCenter = playerPos;
                }

                return null;
            }

            searchAngleIteration++;

            int xOffset = Math.round((float) (radius * Math.cos(angle)));
            int zOffset = Math.round((float) (radius * Math.sin(angle)));

            BlockPos pos = searchCenter.offset(xOffset, 0, zOffset);

            coordinates = getChunkCoordinates(pos, level, biomesToSearch);
            if (coordinates != null) {
                searchAngleIteration = 0;
                searchRadiusIteration = 0;
                return coordinates;
            }
        }

        return null;
    }

    @Nullable
    private static BlockPos getChunkCoordinates(
            BlockPos pos,
            Level level,
            Collection<Biome> biomesToSearch
    ) {
        if (!biomesToSearch.contains(level.getBiome(pos).value())) {
            return null;
        }

        if (!biomesToSearch.contains(
                level.getBiome(pos.offset(-MIN_BIOME_RADIUS, 0, 0)).value())) {
            return null;
        }

        if (!biomesToSearch.contains(
                level.getBiome(pos.offset(MIN_BIOME_RADIUS, 0, 0)).value())) {
            return null;
        }

        if (!biomesToSearch.contains(
                level.getBiome(pos.offset(0, 0, -MIN_BIOME_RADIUS)).value())) {
            return null;
        }

        if (!biomesToSearch.contains(
                level.getBiome(pos.offset(0, 0, MIN_BIOME_RADIUS)).value())) {
            return null;
        }

        return pos;
    }

    private static void removeInvalidBiomes(
            Holder<Biome> currentBiome,
            Set<Biome> biomesToSearch
    ) {
        biomesToSearch.removeIf(biome -> {
            Holder<Biome> holder = getBiomeHolder(biome);

            return holder == null
                    || holder.is(BiomeTags.IS_OCEAN)
                    || holder.is(BiomeTags.IS_BEACH)
                    || holder.is(BiomeTags.IS_RIVER);
        });

        boolean inNether = currentBiome.is(BiomeTags.IS_NETHER);
        boolean inEnd = currentBiome.is(BiomeTags.IS_END);

        biomesToSearch.removeIf(biome -> {
            Holder<Biome> holder = getBiomeHolder(biome);

            return holder == null
                    || inNether != holder.is(BiomeTags.IS_NETHER)
                    || inEnd != holder.is(BiomeTags.IS_END);
        });
    }

    @Nullable
    private static Holder<Biome> getBiomeHolder(Biome biome) {
        return net.minecraftforge.registries.ForgeRegistries.BIOMES
                .getHolder(biome)
                .orElse(null);
    }

    private static boolean isWaterBiome(Biome biome) {
        Holder<Biome> holder = getBiomeHolder(biome);

        return holder == null
                || holder.is(BiomeTags.IS_OCEAN)
                || holder.is(BiomeTags.IS_BEACH)
                || holder.is(BiomeTags.IS_RIVER);
    }
}


package dragonshoard.arboretum.lepidopterology.worldgen;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.core.worldgen.WorldGenerator;
import dragonshoard.arboretum.lepidopterology.ModuleLepidopterology;
import dragonshoard.arboretum.lepidopterology.tiles.TileCocoon;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.core.world.CoreBlockEntityUtil;

public abstract class CocoonDecorator {

    private CocoonDecorator() {
    }

    public static void decorateCocoons(
            Level level,
            RandomSource random,
            int chunkX,
            int chunkZ
    ) {
        List<IButterfly> butterflies = new ArrayList<>(
                ButterflyManager.butterflyRoot.getIndividualTemplates()
        );

        // Shuffle without requiring java.util.Random.
        for (int i = butterflies.size() - 1; i > 0; i--) {
            int index = random.nextInt(i + 1);
            IButterfly butterfly = butterflies.get(i);
            butterflies.set(i, butterflies.get(index));
            butterflies.set(index, butterfly);
        }

        for (IButterfly butterfly : butterflies) {
            if (genCocoon(level, random, chunkX, chunkZ, butterfly)) {
                return;
            }
        }
    }

    public static boolean genCocoon(
            Level level,
            RandomSource random,
            int chunkX,
            int chunkZ,
            IButterfly butterfly
    ) {
        if (!WorldGenerator.TEST_MODE
                && butterfly.getGenome().getPrimary().getRarity()
                        * ModuleLepidopterology.getGenerateCocoonsAmount()
                        < random.nextFloat() * 100.0F) {
            return false;
        }

        int worldX = chunkX * 16;
        int worldZ = chunkZ * 16;

        BlockPos biomePos = new BlockPos(worldX, level.getMinBuildHeight(), worldZ);
        var biome = level.getBiome(biomePos);

        Set<TagKey<Biome>> speciesTags =
                butterfly.getGenome().getPrimary().getSpawnBiomes();

        boolean biomeMatches = speciesTags.isEmpty();

        if (!biomeMatches) {
            for (TagKey<Biome> tag : speciesTags) {
                if (biome.is(tag)) {
                    biomeMatches = true;
                    break;
                }
            }
        }

        if (!WorldGenerator.TEST_MODE && !biomeMatches) {
            return false;
        }

        for (int tries = 0; tries < 4; tries++) {
            int x = worldX + random.nextInt(16);
            int z = worldZ + random.nextInt(16);

            if (tryGenCocoon(level, x, z, butterfly)) {
                return true;
            }
        }

        return false;
    }

    private static boolean tryGenCocoon(
            Level level,
            int x,
            int z,
            IButterfly butterfly
    ) {
        int y = getYForCocoon(level, x, z);

        if (y < 0) {
            return false;
        }

        BlockPos pos = new BlockPos(x, y, z);

        if (!isValidLocation(level, pos)) {
            return false;
        }

        return setCocoon(level, pos, butterfly);
    }

    private static boolean setCocoon(
            Level level,
            BlockPos pos,
            IButterfly butterfly
    ) {
        Block cocoonBlock = BlockRegistration.SOLID_COCOON.get();

        if (!level.setBlock(pos, cocoonBlock.defaultBlockState(), Block.UPDATE_ALL)) {
            return false;
        }

        BlockState state = level.getBlockState(pos);

        if (!state.is(cocoonBlock)) {
            return false;
        }

        TileCocoon cocoon = CoreBlockEntityUtil.getTile(level, pos, TileCocoon.class);

        if (cocoon == null) {
            return false;
        }

        cocoon.setCaterpillar(butterfly);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);

        return true;
    }

    private static int getYForCocoon(Level level, int x, int z) {
        int y = level.getHeight(
                Heightmap.Types.WORLD_SURFACE,
                x,
                z
        ) - 1;

        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);

        if (!state.is(BlockTags.LEAVES)) {
            return -1;
        }

        do {
            pos = pos.below();
            state = level.getBlockState(pos);
        } while (state.is(BlockTags.LEAVES));

        // The cocoon hangs in the first non-leaf block below the canopy.
        return pos.getY();
    }

    public static boolean isValidLocation(Level level, BlockPos pos) {
        BlockPos posAbove = pos.above();
        BlockState stateAbove = level.getBlockState(posAbove);

        if (!stateAbove.is(BlockTags.LEAVES)) {
            return false;
        }

        BlockPos posBelow = pos.below();
        BlockState stateBelow = level.getBlockState(posBelow);

        return stateBelow.canBeReplaced()
                && stateBelow.getFluidState().isEmpty();
    }
}

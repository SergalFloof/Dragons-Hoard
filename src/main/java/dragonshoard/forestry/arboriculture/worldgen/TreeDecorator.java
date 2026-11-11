package dragonshoard.forestry.arboriculture.worldgen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.tags.BlockTags;


import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.forestry.arboriculture.blocks.BlockForestryLog;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.IGrowthProvider;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.arboriculture.TreeConfig;
import dragonshoard.forestry.core.utils.BlockUtil;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.core.worldgen.WorldGenBase;
import dragonshoard.forestry.core.worldgen.WorldGenerator;

import javax.annotation.Nullable;

public class TreeDecorator {

    private static final List<IAlleleTreeSpecies> SPECIES = new ArrayList<>();
    private static final Map<ResourceLocation, Set<ITree>> biomeCache = new HashMap<>();
    private static int debugChunksLogged;

    public static void decorateTrees(
            Level level,
            RandomSource random,
            int worldX,
            int worldZ) {

        float globalRarity = TreeConfig.getSpawnRarity(null);

        if (!WorldGenerator.TEST_MODE
                && (globalRarity <= 0.0F
                || !TreeConfig.isValidDimension(
                        null,
                        level.dimension().location()))) {
            return;
        }

        if (biomeCache.isEmpty() && !WorldGenerator.TEST_MODE) {
            generateBiomeCache(level);
        }

        int sampledBiomes = 0;
        int cachedSpecies = 0;
        int validPositions = 0;
        int generatorCalls = 0;
        int generatedTrees = 0;

        for (int tries = 0; tries < 4 + random.nextInt(2); tries++) {
            int x = worldX + random.nextInt(16);
            int z = worldZ + random.nextInt(16);

            BlockPos pos = new BlockPos(x, level.getMinBuildHeight(), z);
            Biome biome = level.getBiome(pos).value();

            ResourceLocation biomeId = level.registryAccess()
                        .registryOrThrow(Registries.BIOME)
                        .getKey(biome);

            if (biomeId == null) {
                continue;
            }
            sampledBiomes++;

            Set<ITree> trees = biomeCache.computeIfAbsent(
                    biomeId,
                    key -> new HashSet<>());

            // In test mode, build the cache from the biome actually sampled.
            // Forge's biome registry enumeration can be empty for datapack biomes.
            if (WorldGenerator.TEST_MODE && trees.isEmpty()) {
                for (IAlleleTreeSpecies species : getSpecies()) {
                    IAllele[] template = TreeManager.treeRoot.getTemplate(species);
                    ITreeGenome genome = TreeManager.treeRoot.templateAsGenome(template);
                    trees.add(TreeManager.treeRoot.getTree(level, genome));
                }
            }

            cachedSpecies += trees.size();

            for (ITree tree : trees) {
                String treeUID = tree.getGenome().getPrimary().getUID();

                if (!WorldGenerator.TEST_MODE
                        && !TreeConfig.isValidDimension(
                                treeUID,
                                level.dimension().location())) {
                    continue;
                }

                IAlleleTreeSpecies species = tree.getGenome().getPrimary();

                if (WorldGenerator.TEST_MODE
                        || TreeConfig.getSpawnRarity(species.getUID())
                                * globalRarity >= random.nextFloat()) {

                    pos = getValidPos(level, x, z, tree);

                    if (pos == null) {
                        continue;
                    }
                    validPositions++;

                    if (WorldGenerator.TEST_MODE
                            || species.getGrowthProvider().canSpawn(tree, level, pos)) {
                        generatorCalls++;
                        if (generateTree(tree, level, random, pos)) {
                            generatedTrees++;
                            // A successful tree changes the heightmap. Do not
                            // try another tree in this chunk, or the next
                            // attempt may treat the new canopy as ground.
                            return;
                        }
                    }
                }
            }
        }

        // Keep the temporary diagnostic limited to the first few chunks.
        if (WorldGenerator.TEST_MODE && debugChunksLogged < 8) {
            debugChunksLogged++;
            Log.info(
                    "[Forestry tree test] species={}, cachedBiomes={}, sampledBiomes={}, "
                            + "cachedSpecies={}, validPositions={}, generatorCalls={}, generatedTrees={}",
                    getSpecies().size(), biomeCache.size(), sampledBiomes,
                    cachedSpecies, validPositions, generatorCalls, generatedTrees
            );
        }
    }

    private static boolean generateTree(
            ITree tree,
            Level level,
            RandomSource random,
            BlockPos pos) {

        WorldGenBase generator = tree.getTreeGenerator(level, pos, false);

        // Forestry tree generators implement the Level overload. Calling the
        // WorldGenLevel overload falls back to WorldGenBase's default false.
        // Keep normal growth-position validation enabled even in test mode:
        // it checks that the full tree can fit without replacing existing trees.
        return generator.generate((Level) level, random, pos, false);
    }

    @Nullable
    private static BlockPos getValidPos(
            Level level,
            int x,
            int z,
            ITree tree) {

        int topY = level.getHeight(
                Heightmap.Types.WORLD_SURFACE,
                x,
                z);

        if (topY <= level.getMinBuildHeight()) {
            return null;
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(
                x,
                topY,
                z);

        while (BlockUtil.canReplace(
                level.getBlockState(pos),
                level,
                pos)) {

            pos.move(net.minecraft.core.Direction.DOWN);

            if (pos.getY() <= level.getMinBuildHeight()) {
                return null;
            }
        }

        BlockPos plantingPos = pos.above();

        // Trees canopies extend well beyond their trunk columns. Checking
        // only the sampled column allows a neighboring chunk's tree to be
        // planted in a gap in the canopy, then grow through or above it.
        if (hasNearbyTree(level, plantingPos)) {
            return null;
        }

        return tree.canStay(level, plantingPos)
                ? plantingPos.immutable()
                : null;
    }

    private static boolean hasNearbyTree(Level level, BlockPos center) {
        final int horizontalRadius = 10;
        final int minY = Math.max(
                level.getMinBuildHeight(),
                center.getY() - 12);
        final int maxY = Math.min(
                level.getMaxBuildHeight() - 1,
                center.getY() + 32);

        for (int y = minY; y <= maxY; y++) {
            for (int x = center.getX() - horizontalRadius;
                    x <= center.getX() + horizontalRadius; x++) {
                for (int z = center.getZ() - horizontalRadius;
                        z <= center.getZ() + horizontalRadius; z++) {
                    BlockPos column = new BlockPos(x, center.getY(), z);
                    if (!level.hasChunkAt(column)) {
                        continue;
                    }

                    BlockState state = level.getBlockState(
                            new BlockPos(x, y, z));

                    if (state.is(BlockTags.LEAVES)
                            || state.is(BlockTags.LOGS)
                            || state.getBlock() instanceof BlockAbstractLeaves
                            || state.getBlock() instanceof BlockForestryLog<?>) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static List<IAlleleTreeSpecies> getSpecies() {
        if (!SPECIES.isEmpty()) {
            return SPECIES;
        }

        for (IAllele allele : AlleleManager.alleleRegistry
                .getRegisteredAlleles(EnumTreeChromosome.SPECIES)) {

            if (allele instanceof IAlleleTreeSpecies treeSpecies
                    && (WorldGenerator.TEST_MODE
                    || TreeConfig.getSpawnRarity(treeSpecies.getUID()) > 0)) {
                SPECIES.add(treeSpecies);
            }
        }

        return SPECIES;
    }

    private static void generateBiomeCache(Level level) {
        for (IAlleleTreeSpecies species : getSpecies()) {
            IAllele[] template = TreeManager.treeRoot.getTemplate(species);
            ITreeGenome genome = TreeManager.treeRoot.templateAsGenome(template);
            ITree tree = TreeManager.treeRoot.getTree(level, genome);

            String treeUID = genome.getPrimary().getUID();
            IGrowthProvider growthProvider = species.getGrowthProvider();

            for (Biome biome : level.registryAccess()
                    .registryOrThrow(Registries.BIOME)
                    .stream()
                    .toList()) {
                ResourceLocation biomeId = level.registryAccess()
                        .registryOrThrow(Registries.BIOME)
                        .getKey(biome);

                if (biomeId == null) {
                    continue;
                }

                if (WorldGenerator.TEST_MODE
                        || (growthProvider.isBiomeValid(tree, biome)
                        && TreeConfig.isValidBiome(treeUID, biome))) {

                    biomeCache.computeIfAbsent(
                            biomeId,
                            key -> new HashSet<>()
                    ).add(tree);
                }
            }
        }
    }
}
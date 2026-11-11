package dragonshoard.forestry.apiculture.flowers;

import com.google.common.base.Preconditions;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.HashMultimap;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.FlowerManager;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.core.IBlockPosPredicate;
import dragonshoard.forestry.api.genetics.IFlowerAcceptableRule;
import dragonshoard.forestry.api.genetics.IFlowerGrowthHelper;
import dragonshoard.forestry.api.genetics.IFlowerGrowthRule;
import dragonshoard.forestry.api.genetics.IFlowerRegistry;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.core.utils.BlockStateSet;
import dragonshoard.forestry.core.utils.VectUtil;
import dragonshoard.forestry.core.utils.WeightedCollection;

public final class FlowerRegistry implements IFlowerRegistry, IFlowerGrowthHelper {

    private final HashMultimap<String, IFlowerAcceptableRule> registeredRules;
    private final HashMultimap<String, Block> acceptableBlocks;
    private final Map<String, BlockStateSet> acceptableBlockStates;
    private final HashMultimap<String, Flower> plantableFlowers;

    private final ArrayListMultimap<String, IFlowerGrowthRule> growthRules;
    private final Map<String, WeightedCollection<Flower>> chances;

    public FlowerRegistry() {
        this.registeredRules = HashMultimap.create();
        this.acceptableBlocks = HashMultimap.create();
        this.acceptableBlockStates = new HashMap<>();
        this.plantableFlowers = HashMultimap.create();
        this.growthRules = ArrayListMultimap.create();
        this.chances = new HashMap<>();

        registerVanillaGrowthRules();
    }

    @Override
    public void registerAcceptableFlower(Block block, String... flowerTypes) {
        for (String flowerType : flowerTypes) {
            if (flowerType == null) {
                throw new NullPointerException(
                        "Tried to register flower with null type. " + block);
            }

            this.acceptableBlocks.get(flowerType).add(block);
        }
    }

    @Override
    public void registerAcceptableFlower(BlockState blockState, String... flowerTypes) {
        for (String flowerType : flowerTypes) {
            if (flowerType == null) {
                throw new NullPointerException(
                        "Tried to register flower with null type. " + blockState);
            }

            this.getAcceptedBlockStates(flowerType).add(blockState);
        }
    }

    @Override
    public void registerAcceptableFlowerRule(
            IFlowerAcceptableRule acceptableFlower,
            String... flowerTypes) {

        for (String flowerType : flowerTypes) {
            if (flowerType == null) {
                throw new NullPointerException(
                        "Tried to register flower with null type. " + acceptableFlower);
            }

            this.registeredRules.put(flowerType, acceptableFlower);
        }
    }

    @Override
    public void registerPlantableFlower(
            BlockState blockState,
            double weight,
            String... flowerTypes) {

        Preconditions.checkNotNull(blockState);
        Preconditions.checkArgument(
                blockState.isAir() == false,
                "Tried to register AIR as a flower. Bad idea.");

        if (weight <= 0.0) {
            weight = 0.0;
        }

        if (weight >= 1.0) {
            weight = 1.0;
        }

        Flower newFlower = new Flower(blockState, weight);

        for (String flowerType : flowerTypes) {
            Preconditions.checkNotNull(
                    flowerType,
                    "Tried to register flower with null type. " + blockState);

            Set<Flower> flowers = this.plantableFlowers.get(flowerType);
            flowers.add(newFlower);

            Set<BlockState> blocks = this.getAcceptedBlockStates(flowerType);
            blocks.add(blockState);

            this.chances.remove(flowerType);
        }
    }

    private static Vec3i getArea(IBeeGenome genome, IBeeModifier beeModifier) {
        Vec3i genomeTerritory = genome.getTerritory();
        float housingModifier = beeModifier.getTerritoryModifier(genome, 1.0F);

        return VectUtil.scale(genomeTerritory, housingModifier * 3.0F);
    }

    @Override
    public List<BlockPos> getAcceptedFlowerCoordinates(
            IBeeHousing beeHousing,
            IBee bee,
            String flowerType,
            int maxFlowers) {

        List<BlockPos> flowerCoords = new ArrayList<>();

        Level level = beeHousing.getWorldObj();
        IBlockPosPredicate acceptedFlowerPredicate =
                createAcceptedFlowerPredicate(flowerType);

        Iterator<BlockPos.MutableBlockPos> areaIterator =
                getAreaIterator(beeHousing, bee);

        while (areaIterator.hasNext() && flowerCoords.size() < maxFlowers) {
            BlockPos.MutableBlockPos pos = areaIterator.next();

            if (acceptedFlowerPredicate.test(level, pos)) {
                flowerCoords.add(pos.immutable());
            }
        }

        return flowerCoords;
    }

    @Override
    public Iterator<BlockPos.MutableBlockPos> getAreaIterator(
            IBeeHousing beeHousing,
            IBee bee) {

        IBeeModifier beeModifier =
                BeeManager.beeRoot.createBeeHousingModifier(beeHousing);

        Vec3i area = getArea(bee.getGenome(), beeModifier);

        BlockPos minPos = beeHousing.getCoordinates().offset(
                -area.getX() / 2,
                -area.getY() / 2,
                -area.getZ() / 2);

        BlockPos maxPos = minPos.offset(area);

        Level level = beeHousing.getWorldObj();

        return VectUtil.getAllInBoxFromCenterMutable(
                level,
                minPos,
                beeHousing.getCoordinates(),
                maxPos);
    }

    @Override
    @Deprecated
    public boolean isAcceptedFlower(String flowerType, Level level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) {
            // Avoid checking until the flower's position is loaded.
            return true;
        }

        BlockState blockState = level.getBlockState(pos);

        Set<IFlowerAcceptableRule> acceptedCustom =
                this.registeredRules.get(flowerType);

        for (IFlowerAcceptableRule acceptableFlower : acceptedCustom) {
            if (acceptableFlower.isAcceptableFlower(
                    blockState, level, pos, flowerType)) {
                return true;
            }
        }

        Set<BlockState> acceptedBlockStates =
                this.getAcceptedBlockStates(flowerType);

        Set<Block> acceptedBlocks =
                this.acceptableBlocks.get(flowerType);

        return isAcceptedFlower(
                blockState,
                acceptedBlocks,
                acceptedBlockStates);
    }

    private Set<BlockState> getAcceptedBlockStates(String flowerType) {
        return this.acceptableBlockStates.computeIfAbsent(
                flowerType,
                key -> new BlockStateSet());
    }

    @Override
    public IBlockPosPredicate createAcceptedFlowerPredicate(String flowerType) {
        Set<IFlowerAcceptableRule> acceptableRules =
                this.registeredRules.get(flowerType);

        Set<BlockState> acceptedBlockStates =
                this.getAcceptedBlockStates(flowerType);

        Set<Block> acceptedBlocks =
                this.acceptableBlocks.get(flowerType);

        return new AcceptedFlowerPredicate(
                flowerType,
                acceptableRules,
                acceptedBlocks,
                acceptedBlockStates);
    }

    private static boolean isAcceptedFlower(
            BlockState blockState,
            Set<Block> acceptedBlocks,
            Set<BlockState> acceptedBlockStates) {

        Block block = blockState.getBlock();

        return acceptedBlocks.contains(block)
                || acceptedBlockStates.contains(blockState);
    }

    @Override
    @Deprecated
    public boolean growFlower(
            String flowerType,
            Level level,
            IIndividual individual,
            BlockPos pos) {

        if (!this.growthRules.containsKey(flowerType)) {
            return false;
        }

        for (IFlowerGrowthRule rule : this.growthRules.get(flowerType)) {
            if (rule.growFlower(this, flowerType, level, pos)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean growFlower(
            String flowerType,
            Level level,
            IIndividual individual,
            BlockPos pos,
            Collection<BlockState> potentialFlowers) {

        if (!this.growthRules.containsKey(flowerType)) {
            return false;
        }

        List<IFlowerGrowthRule> rules = this.growthRules.get(flowerType);

        Collections.shuffle(rules, new Random(level.random.nextLong()));

        for (IFlowerGrowthRule rule : rules) {
            if (rule.growFlower(
                    this,
                    flowerType,
                    level,
                    pos,
                    potentialFlowers)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void registerGrowthRule(
            IFlowerGrowthRule rule,
            String... flowerTypes) {

        Preconditions.checkNotNull(rule);

        for (String flowerType : flowerTypes) {
            this.growthRules.get(flowerType).add(rule);
        }
    }

    @Nullable
    public Flower getRandomPlantableFlower(String flowerType, Random random) {
        WeightedCollection<Flower> flowerChances =
                getFlowerChances(flowerType);

        return flowerChances.getRandom(random);
    }

    private WeightedCollection<Flower> getFlowerChances(String flowerType) {
        if (!this.chances.containsKey(flowerType)) {
            WeightedCollection<Flower> flowerChances =
                    new WeightedCollection<>();

            for (Flower flower : this.plantableFlowers.get(flowerType)) {
                if (flower.isPlantable()) {
                    flowerChances.put(flower.getWeight(), flower);
                }
            }

            this.chances.put(flowerType, flowerChances);
        }

        return this.chances.get(flowerType);
    }

    private void registerVanillaGrowthRules() {
        registerGrowthRule(
                new GrowthRuleDirtGrass(),
                FlowerManager.FlowerTypeVanilla,
                FlowerManager.FlowerTypeSnow);

        registerGrowthRule(
                new GrowthRuleSnow(),
                FlowerManager.FlowerTypeSnow);

        registerGrowthRule(
                new GrowthRuleMycelium(),
                FlowerManager.FlowerTypeMushrooms);

        registerGrowthRule(
                new GrowthRuleNone(),
                FlowerManager.FlowerTypeEnd);

        registerGrowthRule(
                new GrowthRuleFertilize(Blocks.MELON_STEM, Blocks.PUMPKIN_STEM),
                FlowerManager.FlowerTypeGourd);

        registerGrowthRule(
                new GrowthRuleFertilize(Blocks.WHEAT),
                FlowerManager.FlowerTypeWheat);
    }

    @Override
    @Deprecated
    public boolean plantRandomFlower(
            String flowerType,
            Level level,
            BlockPos pos) {

        Flower flower = getRandomPlantableFlower(
                flowerType,
                new Random(level.random.nextLong()));

        return flower != null
                && level.setBlock(pos, flower.getBlockState(), 3);
    }

    @Override
    public boolean plantRandomFlower(
            String flowerType,
            Level level,
            BlockPos pos,
            Collection<BlockState> potentialFlowers) {

        WeightedCollection<Flower> flowerChances =
                getFlowerChances(flowerType);

        WeightedCollection<BlockState> potentialChances =
                new WeightedCollection<>();

        for (Map.Entry<Double, Flower> entry : flowerChances.entrySet()) {
            Flower flower = entry.getValue();
            BlockState blockState = flower.getBlockState();

            if (potentialFlowers.contains(blockState)) {
                potentialChances.put(entry.getKey(), blockState);
            }
        }

        BlockState blockState = potentialChances.getRandom(
                new Random(level.random.nextLong()));

        return blockState != null
                && level.setBlock(pos, blockState, 3);
    }

    private static class AcceptedFlowerPredicate implements IBlockPosPredicate {

        private final String flowerType;
        private final Set<IFlowerAcceptableRule> acceptableRules;
        private final Set<Block> acceptedBlocks;
        private final Set<BlockState> acceptedBlockStates;

        public AcceptedFlowerPredicate(
                String flowerType,
                Set<IFlowerAcceptableRule> acceptableRules,
                Set<Block> acceptedBlocks,
                Set<BlockState> acceptedBlockStates) {

            this.flowerType = flowerType;
            this.acceptableRules = acceptableRules;
            this.acceptedBlocks = acceptedBlocks;
            this.acceptedBlockStates = acceptedBlockStates;
        }

        @Override
        public boolean test(Level level, BlockPos blockPos) {
            if (level.hasChunkAt(blockPos)) {
                BlockState blockState = level.getBlockState(blockPos);

                if (!blockState.isAir()) {
                    for (IFlowerAcceptableRule acceptableRule : acceptableRules) {
                        if (acceptableRule.isAcceptableFlower(
                                blockState,
                                level,
                                blockPos,
                                flowerType)) {
                            return true;
                        }
                    }

                    return isAcceptedFlower(
                            blockState,
                            acceptedBlocks,
                            acceptedBlockStates);
                }
            }

            return false;
        }
    }
}
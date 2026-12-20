
package dragonshoard.arboretum.arboriculture.genetics;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.arboriculture.EnumTreeChromosome;
import dragonshoard.arboretum.api.arboriculture.IAlleleLeafEffect;
import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.IArboristTracker;
import dragonshoard.arboretum.api.arboriculture.IFruitProvider;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.api.arboriculture.ITreeMutation;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleBoolean;
import dragonshoard.arboretum.api.genetics.IChromosome;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.api.genetics.IFruitFamily;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.arboriculture.genetics.alleles.AlleleFruits;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.genetics.Chromosome;
import dragonshoard.arboretum.core.genetics.Individual;
import dragonshoard.arboretum.core.worldgen.WorldGenBase;
import dragonshoard.core.util.Translator;

public class Tree extends Individual implements ITree {

    private final ITreeGenome genome;

    @Nullable
    private ITreeGenome mate;

    public Tree(ITreeGenome genome) {
        this.genome = genome;
    }

    public Tree(CompoundTag tag) {
        super(tag);

        if (tag.contains("Genome", CompoundTag.TAG_COMPOUND)) {
            this.genome = new TreeGenome(tag.getCompound("Genome"));
        } else {
            throw new IllegalArgumentException("NBT has no Genome: " + tag);
        }

        if (tag.contains("Mate", CompoundTag.TAG_COMPOUND)) {
            mate = new TreeGenome(tag.getCompound("Mate"));
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag = super.writeToNBT(tag);

        CompoundTag genomeTag = new CompoundTag();
        genome.writeToNBT(genomeTag);
        tag.put("Genome", genomeTag);

        if (mate != null) {
            CompoundTag mateTag = new CompoundTag();
            mate.writeToNBT(mateTag);
            tag.put("Mate", mateTag);
        }

        return tag;
    }

    /* INTERACTION */

    @Override
    public void mate(ITree other) {
        mate = new TreeGenome(other.getGenome().getChromosomes());
    }

    /* EFFECTS */

    @Override
    public IEffectData[] doEffect(
            IEffectData[] storedData,
            Level level,
            BlockPos pos) {

        IAlleleLeafEffect effect = (IAlleleLeafEffect) genome.getActiveAllele(
                EnumTreeChromosome.EFFECT
        );

        storedData[0] = doEffect(effect, storedData[0], level, pos);

        // Return if the primary effect cannot be combined.
        if (!effect.isCombinable()) {
            return storedData;
        }

        IAlleleLeafEffect secondary = (IAlleleLeafEffect) genome.getInactiveAllele(
                EnumTreeChromosome.EFFECT
        );

        if (!secondary.isCombinable()) {
            return storedData;
        }

        storedData[1] = doEffect(secondary, storedData[1], level, pos);

        return storedData;
    }

    private IEffectData doEffect(
            IAlleleLeafEffect effect,
            IEffectData storedData,
            Level level,
            BlockPos pos) {

        storedData = effect.validateStorage(storedData);
        return effect.doEffect(genome, storedData, level, pos);
    }

    @Override
    public IEffectData[] doFX(
            IEffectData[] storedData,
            Level level,
            BlockPos pos) {
        return storedData;
    }

    /* GROWTH */

    @Override
    public WorldGenBase getTreeGenerator(
            Level level,
            BlockPos pos,
            boolean wasBonemealed
    ) {
        return genome.getPrimary()
                .getGenerator()
                .getWorldGenerator(this);
    }

    @Override
    public boolean canStay(BlockGetter level, BlockPos pos) {
        BlockPos soilPos = pos.below();

        return level.getBlockState(soilPos).isFaceSturdy(
                level,
                soilPos,
                Direction.UP
        );
    }

    @Override
    @Nullable
    public BlockPos canGrow(
            Level level,
            BlockPos pos,
            int expectedGirth,
            int expectedHeight) {

        return TreeGrowthHelper.canGrow(
                level,
                genome,
                pos,
                expectedGirth,
                expectedHeight
        );
    }

    @Override
    public int getRequiredMaturity() {
        return genome.getMaturationTime();
    }

    @Override
    public int getGirth() {
        return genome.getGirth();
    }

    @Override
    public int getResilience() {
        int base = (int) (
                genome.getFertility() * genome.getSappiness() * 100
        );

        return (base > 1 ? base : 1) * 10;
    }

    @Override
    public float getHeightModifier() {
        return genome.getHeight();
    }

    @Override
    public boolean setLeaves(
            Level level,
            @Nullable GameProfile owner,
            BlockPos pos,
            RandomSource random) {

        return genome.getPrimary()
                .getGenerator()
                .setLeaves(genome, level, owner, pos, new RandomSourceAdapter(random));
    }

    @Override
    public boolean setLeaves(
            Level level,
            @Nullable GameProfile owner,
            BlockPos pos) {

        return genome.getPrimary()
                .getGenerator()
                .setLeaves(genome, level, owner, pos);
    }

    @Override
    public boolean setLogBlock(
            Level level,
            BlockPos pos,
            Direction direction) {

        return genome.getPrimary()
                .getGenerator()
                .setLogBlock(genome, level, pos, direction);
    }

    @Override
    public boolean allowsFruitBlocks() {
        IFruitProvider provider = genome.getFruitProvider();

        if (!provider.requiresFruitBlocks()) {
            return false;
        }

        Collection<IFruitFamily> suitable =
                genome.getPrimary().getSuitableFruit();

        return suitable.contains(provider.getFamily());
    }

    @Override
    public boolean trySpawnFruitBlock(
            Level level,
            RandomSource random,
            BlockPos pos) {

        IFruitProvider provider = genome.getFruitProvider();

        Collection<IFruitFamily> suitable =
                genome.getPrimary().getSuitableFruit();

        return suitable.contains(provider.getFamily())
                && provider.trySpawnFruitBlock(
                        genome,
                        level,
                        new RandomSourceAdapter(random),
                        pos
                );
    }

    /* INFORMATION */

    @Override
    public ITreeGenome getGenome() {
        return genome;
    }

    @Override
    public ITree copy() {
        CompoundTag tag = new CompoundTag();
        writeToNBT(tag);
        return new Tree(tag);
    }

    @Nullable
    @Override
    public ITreeGenome getMate() {
        return mate;
    }

    @Override
    public boolean isPureBred(EnumTreeChromosome chromosome) {
        return genome.getActiveAllele(chromosome)
                .getUID()
                .equals(
                        genome.getInactiveAllele(chromosome).getUID()
                );
    }

    @Override
    public void addTooltip(List<String> list) {

        // No information is available until the tree has been analyzed.
        if (!isAnalyzed) {
            list.add("<" + Translator.translateToLocal("for.gui.unknown") + ">");
            return;
        }

        IAlleleTreeSpecies primary = genome.getPrimary();
        IAlleleTreeSpecies secondary = genome.getSecondary();

        if (!isPureBred(EnumTreeChromosome.SPECIES)) {
            list.add(
                    ChatFormatting.BLUE
                            + Translator.translateToLocalUnformatted("for.trees.hybrid")
                            .replace("%PRIMARY", primary.getAlleleName())
                            .replace("%SECONDARY", secondary.getAlleleName())
            );
        }

        String sappiness = ChatFormatting.GOLD
                + "S: "
                + genome.getActiveAllele(
                        EnumTreeChromosome.SAPPINESS
                ).getAlleleName();

        String maturation = ChatFormatting.RED
                + "M: "
                + genome.getActiveAllele(
                        EnumTreeChromosome.MATURATION
                ).getAlleleName();

        String height = ChatFormatting.LIGHT_PURPLE
                + "H: "
                + genome.getActiveAllele(
                        EnumTreeChromosome.HEIGHT
                ).getAlleleName();

        String girth = ChatFormatting.AQUA
                + "G: "
                + String.format("%sx%s", genome.getGirth(), genome.getGirth());

        String saplings = ChatFormatting.YELLOW
                + "S: "
                + genome.getActiveAllele(
                        EnumTreeChromosome.FERTILITY
                ).getAlleleName();

        String yield = ChatFormatting.WHITE
                + "Y: "
                + genome.getActiveAllele(
                        EnumTreeChromosome.YIELD
                ).getAlleleName();

        list.add(String.format("%s, %s", saplings, maturation));
        list.add(String.format("%s, %s", height, girth));
        list.add(String.format("%s, %s", yield, sappiness));

        IAlleleBoolean fireproof = (IAlleleBoolean) genome.getActiveAllele(
                EnumTreeChromosome.FIREPROOF
        );

        if (fireproof.getValue()) {
            list.add(
                    ChatFormatting.RED
                            + Translator.translateToLocal("for.gui.fireresist")
            );
        }

        IAllele fruit = genome.getActiveAllele(EnumTreeChromosome.FRUITS);

        if (fruit != AlleleFruits.fruitNone) {
            String strike = "";

            if (!canBearFruit()) {
                strike = ChatFormatting.STRIKETHROUGH.toString();
            }

            list.add(
                    strike
                            + ChatFormatting.GREEN
                            + "F: "
                            + genome.getFruitProvider().getDescription()
            );
        }
    }

    /* REPRODUCTION */

    @Override
    public List<ITree> getSaplings(
            Level level,
            @Nullable GameProfile playerProfile,
            BlockPos pos,
            float modifier) {

        List<ITree> products = new ArrayList<>();

        float chance = genome.getFertility() * modifier;

        if (level.getRandom().nextFloat() <= chance) {
            if (mate == null) {
                products.add(
                        TreeManager.treeRoot.getTree(
                                level,
                                new TreeGenome(genome.getChromosomes())
                        )
                );
            } else {
                products.add(
                        createOffspring(level, mate, playerProfile, pos)
                );
            }
        }

        return products;
    }

    private ITree createOffspring(
            Level level,
            ITreeGenome mate,
            @Nullable GameProfile playerProfile,
            BlockPos pos) {

        IChromosome[] chromosomes =
                new IChromosome[genome.getChromosomes().length];

        IChromosome[] parent1 = genome.getChromosomes();
        IChromosome[] parent2 = mate.getChromosomes();

        // Check for mutation. Replace one of the parents with the mutation
        // template if a mutation occurs.
        IChromosome[] mutated = mutateSpecies(
                level,
                playerProfile,
                pos,
                genome,
                mate
        );

        if (mutated == null) {
            mutated = mutateSpecies(
                    level,
                    playerProfile,
                    pos,
                    mate,
                    genome
            );
        }

        if (mutated != null) {
            return new Tree(new TreeGenome(mutated));
        }

        for (int i = 0; i < parent1.length; i++) {
            if (parent1[i] != null && parent2[i] != null) {
                chromosomes[i] = Chromosome.inheritChromosome(
                        level.getRandom(),
                        parent1[i],
                        parent2[i]
                );
            }
        }

        return new Tree(new TreeGenome(chromosomes));
    }

    @Nullable
    private static IChromosome[] mutateSpecies(
            Level level,
            @Nullable GameProfile playerProfile,
            BlockPos pos,
            ITreeGenome genomeOne,
            ITreeGenome genomeTwo) {

        IChromosome[] parent1 = genomeOne.getChromosomes();
        IChromosome[] parent2 = genomeTwo.getChromosomes();

        ITreeGenome genome0;
        ITreeGenome genome1;

        IAlleleTreeSpecies allele0;
        IAlleleTreeSpecies allele1;

        if (level.getRandom().nextBoolean()) {
            allele0 = (IAlleleTreeSpecies) parent1[
                    EnumTreeChromosome.SPECIES.ordinal()
            ].getPrimaryAllele();

            allele1 = (IAlleleTreeSpecies) parent2[
                    EnumTreeChromosome.SPECIES.ordinal()
            ].getSecondaryAllele();

            genome0 = genomeOne;
            genome1 = genomeTwo;
        } else {
            allele0 = (IAlleleTreeSpecies) parent2[
                    EnumTreeChromosome.SPECIES.ordinal()
            ].getPrimaryAllele();

            allele1 = (IAlleleTreeSpecies) parent1[
                    EnumTreeChromosome.SPECIES.ordinal()
            ].getSecondaryAllele();

            genome0 = genomeTwo;
            genome1 = genomeOne;
        }

        IArboristTracker breedingTracker = null;

        if (playerProfile != null) {
            breedingTracker = TreeManager.treeRoot.getBreedingTracker(
                    level,
                    playerProfile
            );
        }

        List<IMutation> combinations = TreeManager.treeRoot.getCombinations(
                allele0,
                allele1,
                true
        );

        for (IMutation mutation : combinations) {
            ITreeMutation treeMutation = (ITreeMutation) mutation;

            // Stop blacklisted species.
            // if (BeeManager.breedingManager.isBlacklisted(mutation.getTemplate()[0].getUID())) {
            //     continue;
            // }

            float chance = treeMutation.getChance(
                    level,
                    pos,
                    allele0,
                    allele1,
                    genome0,
                    genome1
            );

            if (chance <= 0) {
                continue;
            }

            // Boost chance for researched mutations.
            if (breedingTracker != null
                    && breedingTracker.isResearched(treeMutation)) {

                float mutationBoost = chance
                        * (Config.researchMutationBoostMultiplier - 1.0f);

                mutationBoost = Math.min(
                        Config.maxResearchMutationBoostPercent,
                        mutationBoost
                );

                chance += mutationBoost;
            }

            if (chance > level.getRandom().nextFloat() * 100) {
                return TreeManager.treeRoot.templateAsChromosomes(
                        treeMutation.getTemplate()
                );
            }
        }

        return null;
    }

    /* PRODUCTION */

    @Override
    public boolean canBearFruit() {
        return genome.getPrimary()
                .getSuitableFruit()
                .contains(genome.getFruitProvider().getFamily());
    }

    @Override
    public Map<ItemStack, Float> getProducts() {
        return genome.getFruitProvider().getProducts();
    }

    @Override
    public Map<ItemStack, Float> getSpecialties() {
        return genome.getFruitProvider().getSpecialty();
    }

    @Override
    public NonNullList<ItemStack> produceStacks(
            Level level,
            BlockPos pos,
            int ripeningTime) {

        return genome.getFruitProvider().getFruits(
                genome,
                level,
                pos,
                ripeningTime
        );
    }
    
    private static class RandomSourceAdapter extends Random {

        private final RandomSource randomSource;

        private RandomSourceAdapter(RandomSource randomSource) {
            this.randomSource = randomSource;
        }

        @Override
        protected int next(int bits) {
            return randomSource.nextInt() >>> (Integer.SIZE - bits);
        }
    }
}

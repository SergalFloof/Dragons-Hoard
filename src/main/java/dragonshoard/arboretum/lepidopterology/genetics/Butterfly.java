
package dragonshoard.arboretum.lepidopterology.genetics;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import java.util.Set;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.util.RandomSource;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.IErrorState;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;
import dragonshoard.arboretum.api.genetics.IChromosome;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.arboretum.api.lepidopterology.EnumFlutterType;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflySpecies;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.api.lepidopterology.IButterflyCocoon;
import dragonshoard.arboretum.api.lepidopterology.IButterflyGenome;
import dragonshoard.arboretum.api.lepidopterology.IButterflyMutation;
import dragonshoard.arboretum.api.lepidopterology.IButterflyNursery;
import dragonshoard.arboretum.api.lepidopterology.IEntityButterfly;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.genetics.Chromosome;
import dragonshoard.arboretum.core.genetics.GenericRatings;
import dragonshoard.arboretum.core.genetics.IndividualLiving;
import dragonshoard.arboretum.core.utils.ClimateUtil;
import dragonshoard.arboretum.lepidopterology.ModuleLepidopterology;
import dragonshoard.core.util.Translator;

public class Butterfly extends IndividualLiving implements IButterfly {

	private static final RandomSource RAND = RandomSource.create();

    private final IButterflyGenome genome;

    @Nullable
    private IButterflyGenome mate;

    // Constructors

    public Butterfly(CompoundTag nbt) {
        super(nbt);

        if (nbt.contains("Genome", CompoundTag.TAG_COMPOUND)) {
            genome = new ButterflyGenome(nbt.getCompound("Genome"));
        } else {
            genome = ButterflyManager.butterflyRoot.templateAsGenome(
                    ButterflyManager.butterflyRoot.getDefaultTemplate()
            );
        }

        if (nbt.contains("Mate", CompoundTag.TAG_COMPOUND)) {
            mate = new ButterflyGenome(nbt.getCompound("Mate"));
        }
    }

    public Butterfly(IButterflyGenome genome) {
        super(genome.getLifespan());
        this.genome = genome;
    }

    // Information

    @Override
    public void addTooltip(List<String> list) {
        IAlleleButterflySpecies primary = genome.getPrimary();
        IAlleleButterflySpecies secondary = genome.getSecondary();

        if (!isPureBred(EnumButterflyChromosome.SPECIES)) {
            list.add(
                    ChatFormatting.BLUE
                            + Translator.translateToLocal("for.butterflies.hybrid")
                                    .replace("%PRIMARY", primary.getAlleleName())
                                    .replace("%SECONDARY", secondary.getAlleleName())
            );
        }

        if (getMate() != null) {
            list.add(
                    ChatFormatting.RED
                            + Translator.translateToLocal("for.gui.fecundated")
                                    .toUpperCase(Locale.ENGLISH)
            );
        }

        list.add(
                ChatFormatting.YELLOW
                        + genome.getActiveAllele(EnumButterflyChromosome.SIZE)
                                .getAlleleName()
        );

        list.add(
                ChatFormatting.DARK_GREEN
                        + genome.getActiveAllele(EnumButterflyChromosome.SPEED)
                                .getAlleleName()
        );

        list.add(
                genome.getActiveAllele(EnumButterflyChromosome.LIFESPAN)
                        .getAlleleName()
                        + ' '
                        + Translator.translateToLocal("for.gui.life")
        );

        IAlleleTolerance temperatureTolerance =
                (IAlleleTolerance) genome.getActiveAllele(
                        EnumButterflyChromosome.TEMPERATURE_TOLERANCE
                );

        list.add(
                ChatFormatting.GREEN
                        + "T: "
                        + AlleleManager.climateHelper.toDisplay(
                                primary.getTemperature()
                        )
                        + " / "
                        + temperatureTolerance.getAlleleName()
        );

        IAlleleTolerance humidityTolerance =
                (IAlleleTolerance) genome.getActiveAllele(
                        EnumButterflyChromosome.HUMIDITY_TOLERANCE
                );

        list.add(
                ChatFormatting.GREEN
                        + "H: "
                        + AlleleManager.climateHelper.toDisplay(
                                primary.getHumidity()
                        )
                        + " / "
                        + humidityTolerance.getAlleleName()
        );

        list.add(
                ChatFormatting.RED
                        + GenericRatings.rateActivityTime(
                                genome.getNocturnal(),
                                primary.isNocturnal()
                        )
        );

        if (genome.getTolerantFlyer()) {
            list.add(
                    ChatFormatting.WHITE
                            + Translator.translateToLocal(
                                    "for.gui.flyer.tooltip"
                            )
            );
        }
    }

    @Override
    public IButterfly copy() {
        CompoundTag tag = new CompoundTag();
        writeToNBT(tag);
        return new Butterfly(tag);
    }

    @Override
    public IButterflyGenome getGenome() {
        return genome;
    }

    @Nullable
    @Override
    public IButterflyGenome getMate() {
        return mate;
    }

    // Nursery checks

    @Override
    public Set<IErrorState> getCanSpawn(
            IButterflyNursery nursery,
            @Nullable IButterflyCocoon cocoon
    ) {
        Level level = nursery.getWorldObj();

        Set<IErrorState> errorStates = new HashSet<>();

        boolean isDaytime = level.isDay();

        if (!isActiveThisTime(isDaytime)) {
            if (isDaytime) {
                errorStates.add(EnumErrorCode.NOT_NIGHT);
            } else {
                errorStates.add(EnumErrorCode.NOT_DAY);
            }
        }

        IAlleleButterflySpecies species = genome.getPrimary();

        EnumTemperature actualTemperature = nursery.getTemperature();
        EnumTemperature baseTemperature = species.getTemperature();
        EnumTolerance temperatureTolerance = genome.getToleranceTemp();

        EnumHumidity actualHumidity = nursery.getHumidity();
        EnumHumidity baseHumidity = species.getHumidity();
        EnumTolerance humidityTolerance = genome.getToleranceHumid();

        ClimateUtil.addClimateErrorStates(
                actualTemperature,
                actualHumidity,
                baseTemperature,
                temperatureTolerance,
                baseHumidity,
                humidityTolerance,
                errorStates
        );

        return errorStates;
    }

    @Override
    public Set<IErrorState> getCanGrow(
            IButterflyNursery nursery,
            @Nullable IButterflyCocoon cocoon
    ) {
        Set<IErrorState> errorStates = new HashSet<>();

        IAlleleButterflySpecies species = genome.getPrimary();

        EnumTemperature actualTemperature = nursery.getTemperature();
        EnumTemperature baseTemperature = species.getTemperature();
        EnumTolerance temperatureTolerance = genome.getToleranceTemp();

        EnumHumidity actualHumidity = nursery.getHumidity();
        EnumHumidity baseHumidity = species.getHumidity();
        EnumTolerance humidityTolerance = genome.getToleranceHumid();

        ClimateUtil.addClimateErrorStates(
                actualTemperature,
                actualHumidity,
                baseTemperature,
                temperatureTolerance,
                baseHumidity,
                humidityTolerance,
                errorStates
        );

        return errorStates;
    }

    // Environment checks

    @Override
    public boolean canSpawn(Level level, double x, double y, double z) {
        if (!canFly(level)) {
            return false;
        }

        BlockPos pos = BlockPos.containing(x, 0, z);
        var biome = level.getBiome(pos);

        Set<TagKey<Biome>> spawnBiomes =
                genome.getPrimary().getSpawnBiomes();

        if (!spawnBiomes.isEmpty()) {
            boolean matched = spawnBiomes.stream().anyMatch(biome::is);

            if (!matched) {
                return false;
            }

            if (genome.getPrimary().strictSpawnMatch()) {
                boolean hasDisallowedTag =
                        biome.tags().anyMatch(tag -> !spawnBiomes.contains(tag));

                if (hasDisallowedTag) {
                    return false;
                }
            }
        }

        return isAcceptedEnvironment(level, x, y, z);
    }

    @Override
    public boolean canTakeFlight(Level level, double x, double y, double z) {
        return canFly(level)
                && isAcceptedEnvironment(level, x, y, z);
    }

    private boolean canFly(Level level) {
        return (!level.isRaining() || genome.getTolerantFlyer())
                && isActiveThisTime(level.isDay());
    }

    @Override
    public boolean isAcceptedEnvironment(
            Level level,
            double x,
            double y,
            double z
    ) {
        return isAcceptedEnvironment(
                level,
                (int) x,
                (int) y,
                (int) z
        );
    }

    private boolean isAcceptedEnvironment(
            Level level,
            int x,
            int y,
            int z
    ) {
        BlockPos pos = new BlockPos(x, y, z);
        Biome biome = level.getBiome(pos).value();

        EnumTemperature temperature =
                EnumTemperature.getFromBiome(biome, pos);

        EnumHumidity humidity =
                EnumHumidity.getFromValue(
                        biome.getModifiedClimateSettings().downfall()
                );
        return AlleleManager.climateHelper.isWithinLimits(
                temperature,
                humidity,
                genome.getPrimary().getTemperature(),
                genome.getToleranceTemp(),
                genome.getPrimary().getHumidity(),
                genome.getToleranceHumid()
        );
    }

    // Caterpillar generation

    @Nullable
    @Override
    public IButterfly spawnCaterpillar(
            Level level,
            IButterflyNursery nursery
    ) {
        // A mated butterfly is required to produce offspring.
        if (mate == null) {
            return null;
        }

        IChromosome[] chromosomes =
                new IChromosome[genome.getChromosomes().length];

        IChromosome[] parent1 = genome.getChromosomes();
        IChromosome[] parent2 = mate.getChromosomes();

        IChromosome[] mutated1 =
                mutateSpecies(level, nursery, genome, mate);

        if (mutated1 != null) {
            parent1 = mutated1;
        }

        IChromosome[] mutated2 =
                mutateSpecies(level, nursery, mate, genome);

        if (mutated2 != null) {
            parent2 = mutated2;
        }

        for (int i = 0; i < parent1.length; i++) {
            if (parent1[i] != null && parent2[i] != null) {
                chromosomes[i] = Chromosome.inheritChromosome(
                        RAND,
                        parent1[i],
                        parent2[i]
                );
            }
        }

        return new Butterfly(new ButterflyGenome(chromosomes));
    }

    @Nullable
    private static IChromosome[] mutateSpecies(
            Level level,
            IButterflyNursery nursery,
            IGenome genomeOne,
            IGenome genomeTwo
    ) {
        IChromosome[] parent1 = genomeOne.getChromosomes();
        IChromosome[] parent2 = genomeTwo.getChromosomes();

        IGenome genome0;
        IGenome genome1;
        IAllele allele0;
        IAllele allele1;

        if (RAND.nextBoolean()) {
            allele0 = parent1[EnumButterflyChromosome.SPECIES.ordinal()]
                    .getPrimaryAllele();

            allele1 = parent2[EnumButterflyChromosome.SPECIES.ordinal()]
                    .getSecondaryAllele();

            genome0 = genomeOne;
            genome1 = genomeTwo;
        } else {
            allele0 = parent2[EnumButterflyChromosome.SPECIES.ordinal()]
                    .getPrimaryAllele();

            allele1 = parent1[EnumButterflyChromosome.SPECIES.ordinal()]
                    .getSecondaryAllele();

            genome0 = genomeTwo;
            genome1 = genomeOne;
        }

        for (IButterflyMutation mutation :
                ButterflyManager.butterflyRoot.getMutations(true)) {

            float chance = mutation.getChance(
                    level,
                    nursery,
                    allele0,
                    allele1,
                    genome0,
                    genome1
            );

            if (chance > RAND.nextFloat() * 100) {
                return ButterflyManager.butterflyRoot.templateAsChromosomes(
                        mutation.getTemplate()
                );
            }
        }

        return null;
    }

    private boolean isActiveThisTime(boolean isDaytime) {
        if (genome.getNocturnal()) {
            return true;
        }

        return isDaytime != genome.getPrimary().isNocturnal();
    }

    // Butterfly properties

    @Override
    public float getSize() {
        return genome.getSize();
    }

    @Override
    public void mate(IIndividual individual) {
        if (individual instanceof IButterfly butterfly) {
            mate = butterfly.getGenome();
        }
    }

    // Loot

    @Override
    public NonNullList<ItemStack> getLootDrop(
            IEntityButterfly entity,
            boolean playerKill,
            int lootLevel
    ) {
        NonNullList<ItemStack> drops = NonNullList.create();

        Mob mob = entity.getEntity();
        float metabolism = (float) genome.getMetabolism() / 10;

        for (Map.Entry<ItemStack, Float> entry :
                genome.getPrimary().getButterflyLoot().entrySet()) {

            if (mob.getRandom().nextFloat()
                    < entry.getValue() * metabolism) {
                drops.add(entry.getKey().copy());
            }
        }

        return drops;
    }

    @Override
    public NonNullList<ItemStack> getCaterpillarDrop(
            IButterflyNursery nursery,
            boolean playerKill,
            int lootLevel
    ) {
        NonNullList<ItemStack> drops = NonNullList.create();
        float metabolism = (float) genome.getMetabolism() / 10;

        for (Map.Entry<ItemStack, Float> entry :
                genome.getPrimary().getCaterpillarLoot().entrySet()) {

            if (RAND.nextFloat() < entry.getValue() * metabolism) {
                drops.add(entry.getKey().copy());
            }
        }

        return drops;
    }

    @Override
    public NonNullList<ItemStack> getCocoonDrop(IButterflyCocoon cocoon) {
        NonNullList<ItemStack> drops = NonNullList.create();
        float metabolism = (float) genome.getMetabolism() / 10;

        for (Map.Entry<ItemStack, Float> entry :
                genome.getCocoon().getCocoonLoot().entrySet()) {

            if (RAND.nextFloat() < entry.getValue() * metabolism) {
                drops.add(entry.getKey().copy());
            }
        }

        if (ModuleLepidopterology.getSerumChance() > 0
                && RAND.nextFloat()
                < ModuleLepidopterology.getSerumChance() * metabolism) {

            ItemStack serum = ButterflyManager.butterflyRoot.getMemberStack(
                    this,
                    EnumFlutterType.SERUM
            );

            if (ModuleLepidopterology.getSecondSerumChance() > 0
                    && RAND.nextFloat()
                    < ModuleLepidopterology.getSecondSerumChance()
                    * metabolism) {
                serum.setCount(2);
            }

            drops.add(serum);
        }

        if (cocoon.isSolid()) {
            drops.add(
                    ButterflyManager.butterflyRoot.getMemberStack(
                            this,
                            EnumFlutterType.BUTTERFLY
                    )
            );
        }

        return drops;
    }
}

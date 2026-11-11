
package dragonshoard.forestry.apiculture.genetics;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.authlib.GameProfile;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import net.minecraftforge.registries.ForgeRegistries;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.FlowerManager;
import dragonshoard.forestry.api.apiculture.IAlleleBeeEffect;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IApiaristTracker;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeMutation;
import dragonshoard.forestry.api.apiculture.IBeekeepingMode;
import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.core.IErrorState;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleTolerance;
import dragonshoard.forestry.api.genetics.ICheckPollinatable;
import dragonshoard.forestry.api.genetics.IChromosome;
import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.api.genetics.IFlowerProvider;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.IPollinatable;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.errors.EnumErrorCode;
import dragonshoard.forestry.core.genetics.Chromosome;
import dragonshoard.forestry.core.genetics.GenericRatings;
import dragonshoard.forestry.core.genetics.IndividualLiving;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.GeneticsUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.utils.VectUtil;

public class Bee extends IndividualLiving implements IBee {

    private int generation;
    private boolean isNatural = true;

    private final IBeeGenome genome;

    @Nullable
    private IBeeGenome mate;

    /* CONSTRUCTOR */

    public Bee(CompoundTag nbt) {
        super(nbt);

        if (nbt.contains("NA")) {
            isNatural = nbt.getBoolean("NA");
        }

        if (nbt.contains("GEN")) {
            generation = nbt.getInt("GEN");
        }

        if (nbt.contains("Genome")) {
            genome = BeeGenome.fromNBT(nbt.getCompound("Genome"));
        } else {
            genome = BeeDefinition.FOREST.getGenome();
        }

        if (nbt.contains("Mate")) {
            mate = BeeGenome.fromNBT(nbt.getCompound("Mate"));
        }
    }

    public Bee(IBeeGenome genome, IBee mate) {
        this(genome);
        this.mate = mate.getGenome();
    }

    public Bee(IBeeGenome genome) {
        this(genome, true, 0);
    }

    private Bee(IBeeGenome genome, boolean isNatural, int generation) {
        super(genome.getLifespan());
        this.genome = genome;
        this.isNatural = isNatural;
        this.generation = generation;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag = super.writeToNBT(tag);

        if (!isNatural) {
            tag.putBoolean("NA", false);
        }

        if (generation > 0) {
            tag.putInt("GEN", generation);
        }

        return tag;
    }

    @Override
    public void setIsNatural(boolean flag) {
        isNatural = flag;
    }

    @Override
    public boolean isNatural() {
        return isNatural;
    }

    @Override
    public int getGeneration() {
        return generation;
    }

    @Override
    public void mate(IIndividual individual) {
        if (individual instanceof IBee drone) {
            mate = drone.getGenome();
        }
    }

    /* EFFECTS */

    @Override
    public IEffectData[] doEffect(
            IEffectData[] storedData,
            IBeeHousing housing
    ) {
        IAlleleBeeEffect effect = genome.getEffect();

        storedData[0] = doEffect(effect, storedData[0], housing);

        if (!effect.isCombinable()) {
            return storedData;
        }

        IAlleleBeeEffect secondary =
                (IAlleleBeeEffect) genome.getInactiveAllele(
                        EnumBeeChromosome.EFFECT
                );

        if (!secondary.isCombinable()) {
            return storedData;
        }

        storedData[1] = doEffect(secondary, storedData[1], housing);

        return storedData;
    }

    private IEffectData doEffect(
            IAlleleBeeEffect effect,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        storedData = effect.validateStorage(storedData);
        return effect.doEffect(genome, storedData, housing);
    }

    @Override
    public IEffectData[] doFX(
            IEffectData[] storedData,
            IBeeHousing housing
    ) {
        IAlleleBeeEffect effect = genome.getEffect();

        storedData[0] = doFX(effect, storedData[0], housing);

        if (!effect.isCombinable()) {
            return storedData;
        }

        IAlleleBeeEffect secondary =
                (IAlleleBeeEffect) genome.getInactiveAllele(
                        EnumBeeChromosome.EFFECT
                );

        if (!secondary.isCombinable()) {
            return storedData;
        }

        storedData[1] = doFX(secondary, storedData[1], housing);

        return storedData;
    }

    private IEffectData doFX(
            IAlleleBeeEffect effect,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        return effect.doFX(genome, storedData, housing);
    }

    /* INFORMATION */

    @Override
    public IBeeGenome getGenome() {
        return genome;
    }

    @Nullable
    @Override
    public IBeeGenome getMate() {
        return mate;
    }

    @Override
    public IBee copy() {
        CompoundTag tag = new CompoundTag();
        writeToNBT(tag);
        return new Bee(tag);
    }

    @Override
    public boolean canSpawn() {
        return mate != null;
    }

    @Override
    public Set<IErrorState> getCanWork(IBeeHousing housing) {
        Level level = housing.getWorldObj();

        Set<IErrorState> errorStates = new HashSet<>();

        IBeeModifier beeModifier =
                BeeManager.beeRoot.createBeeHousingModifier(housing);

        // Rain needs tolerant flyers.
        if (housing.isRaining() && !canFlyInRain(beeModifier)) {
            errorStates.add(EnumErrorCode.IS_RAINING);
        }

        // Night or darkness requires nocturnal species.
        if (level.isDay()) {
            if (!canWorkDuringDay()) {
                errorStates.add(EnumErrorCode.NOT_NIGHT);
            }
        } else if (!canWorkAtNight(beeModifier)) {
            errorStates.add(EnumErrorCode.NOT_DAY);
        }

        if (housing.getBlockLightValue() > Constants.APIARY_MIN_LEVEL_LIGHT) {
            if (!canWorkDuringDay()) {
                errorStates.add(EnumErrorCode.NOT_GLOOMY);
            }
        } else if (!canWorkAtNight(beeModifier)) {
            errorStates.add(EnumErrorCode.NOT_BRIGHT);
        }

        // Check for the sky, except in the Nether.
        if (level.dimension() != Level.NETHER) {
            if (!housing.canBlockSeeTheSky()
                    && !canWorkUnderground(beeModifier)) {
                errorStates.add(EnumErrorCode.NO_SKY);
            }
        }

        // Climate check.
        IAlleleBeeSpecies species = genome.getPrimary();

        EnumTemperature actualTemperature = housing.getTemperature();
        EnumTemperature beeBaseTemperature = species.getTemperature();
        EnumTolerance beeToleranceTemperature = genome.getToleranceTemp();

        if (!AlleleManager.climateHelper.isWithinLimits(
                actualTemperature,
                beeBaseTemperature,
                beeToleranceTemperature
        )) {
            if (beeBaseTemperature.ordinal() > actualTemperature.ordinal()) {
                errorStates.add(EnumErrorCode.TOO_COLD);
            } else {
                errorStates.add(EnumErrorCode.TOO_HOT);
            }
        }

        EnumHumidity actualHumidity = housing.getHumidity();
        EnumHumidity beeBaseHumidity = species.getHumidity();
        EnumTolerance beeToleranceHumidity = genome.getToleranceHumid();

        if (!AlleleManager.climateHelper.isWithinLimits(
                actualHumidity,
                beeBaseHumidity,
                beeToleranceHumidity
        )) {
            if (beeBaseHumidity.ordinal() > actualHumidity.ordinal()) {
                errorStates.add(EnumErrorCode.TOO_ARID);
            } else {
                errorStates.add(EnumErrorCode.TOO_HUMID);
            }
        }

        return errorStates;
    }

    private boolean canWorkAtNight(IBeeModifier beeModifier) {
        return genome.getPrimary().isNocturnal()
                || genome.getNeverSleeps()
                || beeModifier.isSelfLighted();
    }

    private boolean canWorkDuringDay() {
        return !genome.getPrimary().isNocturnal()
                || genome.getNeverSleeps();
    }

    private boolean canWorkUnderground(IBeeModifier beeModifier) {
        return genome.getCaveDwelling()
                || beeModifier.isSunlightSimulated();
    }

    private boolean canFlyInRain(IBeeModifier beeModifier) {
        return genome.getToleratesRain() || beeModifier.isSealed();
    }

    private boolean isSuitableBiome(Biome biome) {
        EnumTemperature temperature = EnumTemperature.getFromBiome(biome);
        EnumHumidity humidity = EnumHumidity.getFromValue(
                biome.getModifiedClimateSettings().downfall()
        );

        return isSuitableClimate(temperature, humidity);
    }

    private boolean isSuitableClimate(
            EnumTemperature temperature,
            EnumHumidity humidity
    ) {
        return AlleleManager.climateHelper.isWithinLimits(
                temperature,
                humidity,
                genome.getPrimary().getTemperature(),
                genome.getToleranceTemp(),
                genome.getPrimary().getHumidity(),
                genome.getToleranceHumid()
        );
    }

    @Override
    public List<Biome> getSuitableBiomes() {
        List<Biome> suitableBiomes = new ArrayList<>();

        for (Biome biome : ForgeRegistries.BIOMES.getValues()) {
            if (isSuitableBiome(biome)) {
                suitableBiomes.add(biome);
            }
        }

        return suitableBiomes;
    }

    @Override
    public void addTooltip(List<String> list) {

        // No information until analyzed.
        if (!isAnalyzed) {
            list.add("<" + Translator.translateToLocal("for.gui.unknown") + ">");
            return;
        }

        IAlleleBeeSpecies primary = genome.getPrimary();
        IAlleleBeeSpecies secondary = genome.getSecondary();

        if (!isPureBred(EnumBeeChromosome.SPECIES)) {
            list.add(ChatFormatting.BLUE
                    + Translator.translateToLocal("for.bees.hybrid")
                    .replace("%PRIMARY", primary.getAlleleName())
                    .replace("%SECONDARY", secondary.getAlleleName()));
        }

        if (generation > 0) {
            Rarity rarity;

            if (generation >= 1000) {
                rarity = Rarity.EPIC;
            } else if (generation >= 100) {
                rarity = Rarity.RARE;
            } else if (generation >= 10) {
                rarity = Rarity.UNCOMMON;
            } else {
                rarity = Rarity.COMMON;
            }

            String generationString = rarity.getStyleModifier()
                    + Translator.translateToLocalFormatted(
                            "for.gui.beealyzer.generations",
                            generation
                    );

            list.add(generationString);
        }

        IAllele speedAllele =
                genome.getActiveAllele(EnumBeeChromosome.SPEED);

        IAlleleTolerance tempToleranceAllele =
                (IAlleleTolerance) genome.getActiveAllele(
                        EnumBeeChromosome.TEMPERATURE_TOLERANCE
                );

        IAlleleTolerance humidToleranceAllele =
                (IAlleleTolerance) genome.getActiveAllele(
                        EnumBeeChromosome.HUMIDITY_TOLERANCE
                );

        String unlocalizedCustomSpeed = "for.tooltip.worker."
                + speedAllele.getUnlocalizedName().replaceAll("(.*)\\.", "");

        String speed;

        if (Translator.canTranslateToLocal(unlocalizedCustomSpeed)) {
            speed = Translator.translateToLocal(unlocalizedCustomSpeed);
        } else {
            speed = speedAllele.getAlleleName()
                    + ' '
                    + Translator.translateToLocal("for.gui.worker");
        }

        String lifespan = genome.getActiveAllele(EnumBeeChromosome.LIFESPAN)
                .getAlleleName()
                + ' '
                + Translator.translateToLocal("for.gui.life");

        String tempTolerance = ChatFormatting.GREEN
                + "T: "
                + AlleleManager.climateHelper.toDisplay(
                        genome.getPrimary().getTemperature()
                )
                + " / "
                + tempToleranceAllele.getAlleleName();

        String humidTolerance = ChatFormatting.GREEN
                + "H: "
                + AlleleManager.climateHelper.toDisplay(
                        genome.getPrimary().getHumidity()
                )
                + " / "
                + humidToleranceAllele.getAlleleName();

        String flowers = genome.getFlowerProvider().getDescription();

        list.add(lifespan);
        list.add(speed);
        list.add(tempTolerance);
        list.add(humidTolerance);
        list.add(flowers);

        if (genome.getNeverSleeps()) {
            list.add(ChatFormatting.RED
                    + GenericRatings.rateActivityTime(
                            genome.getNeverSleeps(),
                            false
                    ));
        }

        if (genome.getToleratesRain()) {
            list.add(ChatFormatting.WHITE
                    + Translator.translateToLocal("for.gui.flyer.tooltip"));
        }
    }

    @Override
    public void age(Level level, float housingLifespanModifier) {
        IBeekeepingMode mode =
                BeeManager.beeRoot.getBeekeepingMode(level);

        IBeeModifier beeModifier = mode.getBeeModifier();

        float finalModifier = housingLifespanModifier
                * beeModifier.getLifespanModifier(
                        genome,
                        mate,
                        housingLifespanModifier
                );

        super.age(level, finalModifier);
    }

    /* PRODUCTION */

    @Override
    public NonNullList<ItemStack> getProduceList() {
        NonNullList<ItemStack> products = NonNullList.create();

        IAlleleBeeSpecies primary = genome.getPrimary();
        IAlleleBeeSpecies secondary = genome.getSecondary();

        products.addAll(primary.getProductChances().keySet());

        Set<ItemStack> secondaryProducts =
                secondary.getProductChances().keySet();

        // Remove duplicate item types.
        for (ItemStack second : secondaryProducts) {
            boolean skip = false;

            for (ItemStack compare : products) {
                if (ItemStack.isSameItem(second, compare)) {
                    skip = true;
                    break;
                }
            }

            if (!skip) {
                products.add(second);
            }
        }

        return products;
    }

    @Override
    public NonNullList<ItemStack> getSpecialtyList() {
        Set<ItemStack> specialties =
                genome.getPrimary().getSpecialtyChances().keySet();

        NonNullList<ItemStack> specialtyList = NonNullList.create();
        specialtyList.addAll(specialties);

        return specialtyList;
    }

    @Override
    public NonNullList<ItemStack> produceStacks(IBeeHousing housing) {
        Level level = housing.getWorldObj();

        IBeekeepingMode mode =
                BeeManager.beeRoot.getBeekeepingMode(level);

        NonNullList<ItemStack> products = NonNullList.create();

        IAlleleBeeSpecies primary = genome.getPrimary();
        IAlleleBeeSpecies secondary = genome.getSecondary();

        IBeeModifier beeHousingModifier =
                BeeManager.beeRoot.createBeeHousingModifier(housing);

        IBeeModifier beeModeModifier = mode.getBeeModifier();

        // Bee genetic speed * beehousing * beekeeping mode.
        float speed = genome.getSpeed()
                * beeHousingModifier.getProductionModifier(genome, 1.0F)
                * beeModeModifier.getProductionModifier(genome, 1.0F);

        // Primary products.
        for (Map.Entry<ItemStack, Float> entry :
                primary.getProductChances().entrySet()) {
            if (level.random.nextFloat() < entry.getValue() * speed) {
                products.add(entry.getKey().copy());
            }
        }

        // Secondary products.
        for (Map.Entry<ItemStack, Float> entry :
                secondary.getProductChances().entrySet()) {
            if (level.random.nextFloat() < (entry.getValue() / 2.0F) * speed) {
                products.add(entry.getKey().copy());
            }
        }

        // Specialty products.
        if (primary.isJubilant(genome, housing)
                && secondary.isJubilant(genome, housing)) {
            for (Map.Entry<ItemStack, Float> entry :
                    primary.getSpecialtyChances().entrySet()) {
                if (level.random.nextFloat() < entry.getValue() * speed) {
                    products.add(entry.getKey().copy());
                }
            }
        }

        return genome.getFlowerProvider().affectProducts(
                level,
                this,
                housing.getCoordinates(),
                products
        );
    }

    /* REPRODUCTION */

    @Nullable
    @Override
    public IBee spawnPrincess(IBeeHousing housing) {

        // A mated queen is required to produce offspring.
        if (mate == null) {
            return null;
        }

        IBeekeepingMode mode =
                BeeManager.beeRoot.getBeekeepingMode(housing.getWorldObj());

        if (mode.isFatigued(this, housing)) {
            return null;
        }

        return createOffspring(housing, mate, getGeneration() + 1);
    }

    @Override
    public List<IBee> spawnDrones(IBeeHousing housing) {
        Level level = housing.getWorldObj();

        if (mate == null) {
            return Collections.emptyList();
        }

        List<IBee> bees = new ArrayList<>();

        BlockPos housingPos = housing.getCoordinates();

        int toCreate = BeeManager.beeRoot.getBeekeepingMode(level)
                .getFinalFertility(this, level, housingPos);

        if (toCreate <= 0) {
            toCreate = 1;
        }

        for (int i = 0; i < toCreate; i++) {
            IBee offspring = createOffspring(housing, mate, 0);
            offspring.setIsNatural(true);
            bees.add(offspring);
        }

        return bees;
    }

    private IBee createOffspring(
            IBeeHousing housing,
            IBeeGenome mate,
            int generation
    ) {
        Level level = housing.getWorldObj();

        IChromosome[] parent1 = genome.getChromosomes();
        IChromosome[] parent2 = mate.getChromosomes();

        // Check for mutation. Replace one parent with the mutation template
        // if a mutation occurs.
        IChromosome[] mutated1 = mutateSpecies(housing, genome, mate);

        if (mutated1 != null) {
            parent1 = mutated1;
        }

        IChromosome[] mutated2 = mutateSpecies(housing, mate, genome);

        if (mutated2 != null) {
            parent2 = mutated2;
        }

        IChromosome[] chromosomes = new IChromosome[parent1.length];

        for (int i = 0; i < parent1.length; i++) {
            if (parent1[i] != null && parent2[i] != null) {
                chromosomes[i] = Chromosome.inheritChromosome(
                        level.random,
                        parent1[i],
                        parent2[i]
                );
            }
        }

        IBeekeepingMode mode =
                BeeManager.beeRoot.getBeekeepingMode(level);

        return new Bee(
                new BeeGenome(chromosomes),
                mode.isNaturalOffspring(this),
                generation
        );
    }

    @Nullable
    private static IChromosome[] mutateSpecies(
            IBeeHousing housing,
            IBeeGenome genomeOne,
            IBeeGenome genomeTwo
    ) {
        Level level = housing.getWorldObj();

        IChromosome[] parent1 = genomeOne.getChromosomes();
        IChromosome[] parent2 = genomeTwo.getChromosomes();

        IBeeGenome genome0;
        IBeeGenome genome1;

        IAlleleBeeSpecies allele0;
        IAlleleBeeSpecies allele1;

        if (level.random.nextBoolean()) {
            allele0 = (IAlleleBeeSpecies) parent1[
                    EnumBeeChromosome.SPECIES.ordinal()
            ].getPrimaryAllele();

            allele1 = (IAlleleBeeSpecies) parent2[
                    EnumBeeChromosome.SPECIES.ordinal()
            ].getSecondaryAllele();

            genome0 = genomeOne;
            genome1 = genomeTwo;
        } else {
            allele0 = (IAlleleBeeSpecies) parent2[
                    EnumBeeChromosome.SPECIES.ordinal()
            ].getPrimaryAllele();

            allele1 = (IAlleleBeeSpecies) parent1[
                    EnumBeeChromosome.SPECIES.ordinal()
            ].getSecondaryAllele();

            genome0 = genomeTwo;
            genome1 = genomeOne;
        }

        GameProfile playerProfile = housing.getOwner();

        IApiaristTracker breedingTracker =
                BeeManager.beeRoot.getBreedingTracker(level, playerProfile);

        List<IMutation> combinations =
                BeeManager.beeRoot.getCombinations(allele0, allele1, true);

        for (IMutation mutation : combinations) {
            IBeeMutation beeMutation = (IBeeMutation) mutation;

            float chance = beeMutation.getChance(
                    housing,
                    allele0,
                    allele1,
                    genome0,
                    genome1
            );

            if (chance <= 0.0F) {
                continue;
            }

            // Boost chance for researched mutations.
            if (breedingTracker.isResearched(beeMutation)) {
                float mutationBoost = chance
                        * (Config.researchMutationBoostMultiplier - 1.0F);

                mutationBoost = Math.min(
                        Config.maxResearchMutationBoostPercent,
                        mutationBoost
                );

                chance += mutationBoost;
            }

            if (chance > level.random.nextFloat() * 100.0F) {
                breedingTracker.registerMutation(mutation);

                return BeeManager.beeRoot.templateAsChromosomes(
                        mutation.getTemplate()
                );
            }
        }

        return null;
    }

    /* FLOWERS */

    @Nullable
    @Override
    public IIndividual retrievePollen(IBeeHousing housing) {
        IBeeModifier beeModifier =
                BeeManager.beeRoot.createBeeHousingModifier(housing);

        int chance = Math.round(
                genome.getFlowering()
                        * beeModifier.getFloweringModifier(genome, 1.0F)
        );

        Level level = housing.getWorldObj();
        RandomSource random = level.random;

        if (random.nextInt(100) >= chance) {
            return null;
        }

        Vec3i area = getArea(genome, beeModifier);

        Vec3i offset = new BlockPos(
                -area.getX() / 2,
                -area.getY() / 4,
                -area.getZ() / 2
        );

        BlockPos housingPos = housing.getCoordinates();

        for (int i = 0; i < 20; i++) {
            BlockPos randomPos = VectUtil.getRandomPositionInArea(
                    random,
                    area
            );

            BlockPos blockPos = VectUtil.add(
                    housingPos,
                    randomPos,
                    offset
            );

            ICheckPollinatable pollinatable = TileUtil.getTile(
                    level,
                    blockPos,
                    ICheckPollinatable.class
            );

            IIndividual pollen;

            if (pollinatable != null) {
                if (genome.getFlowerProvider().isAcceptedPollinatable(
                        level,
                        pollinatable
                )) {
                    pollen = pollinatable.getPollen();
                } else {
                    pollen = null;
                }
            } else {
                pollen = GeneticsUtil.getPollen(level, blockPos);
            }

            if (pollen != null) {
                return pollen;
            }
        }

        return null;
    }

    @Override
    public boolean pollinateRandom(
            IBeeHousing housing,
            IIndividual pollen
    ) {
        IBeeModifier beeModifier =
                BeeManager.beeRoot.createBeeHousingModifier(housing);

        int chance = (int) (
                genome.getFlowering()
                        * beeModifier.getFloweringModifier(genome, 1.0F)
        );

        Level level = housing.getWorldObj();
        RandomSource random = level.random;

        if (random.nextInt(100) >= chance) {
            return false;
        }

        Vec3i area = getArea(genome, beeModifier);

        Vec3i offset = new BlockPos(
                -area.getX() / 2,
                -area.getY() / 4,
                -area.getZ() / 2
        );

        BlockPos housingPos = housing.getCoordinates();

        for (int i = 0; i < 30; i++) {
            BlockPos randomPos = VectUtil.getRandomPositionInArea(
                    random,
                    area
            );

            BlockPos pos = VectUtil.add(
                    housingPos,
                    randomPos,
                    offset
            );

            ICheckPollinatable checkPollinatable =
                    GeneticsUtil.getCheckPollinatable(level, pos);

            if (checkPollinatable == null) {
                continue;
            }

            if (!genome.getFlowerProvider().isAcceptedPollinatable(
                    level,
                    checkPollinatable
            )) {
                continue;
            }

            if (!checkPollinatable.canMateWith(pollen)) {
                continue;
            }

            IPollinatable realPollinatable =
                    GeneticsUtil.getOrCreatePollinatable(
                            housing.getOwner(),
                            level,
                            pos,
                            Config.pollinateVanillaTrees
                    );

            if (realPollinatable != null) {
                realPollinatable.mateWith(pollen);
                return true;
            }
        }

        return false;
    }

    @Override
    public void plantFlowerRandom(IBeeHousing housing) {
        plantFlowerRandom(housing, null);
    }

    @Nullable
    @Override
    public BlockPos plantFlowerRandom(
            IBeeHousing housing,
            @Nullable List<net.minecraft.world.level.block.state.BlockState> potentialFlowers
    ) {
        IBeeModifier beeModifier =
                BeeManager.beeRoot.createBeeHousingModifier(housing);

        int chance = Math.round(
                genome.getFlowering()
                        * beeModifier.getFloweringModifier(genome, 1.0F)
        );

        Level level = housing.getWorldObj();
        RandomSource random = level.random;

        if (random.nextInt(100) >= chance) {
            return null;
        }

        IFlowerProvider provider = genome.getFlowerProvider();

        Vec3i area = getArea(genome, beeModifier);

        Vec3i offset = new BlockPos(
                -area.getX() / 2,
                -area.getY() / 4,
                -area.getZ() / 2
        );

        BlockPos housingPos = housing.getCoordinates();

        for (int i = 0; i < 10; i++) {
            BlockPos randomPos = VectUtil.getRandomPositionInArea(
                    random,
                    area
            );

            BlockPos pos = VectUtil.add(
                    housingPos,
                    randomPos,
                    offset
            );

            if (potentialFlowers != null) {
                if (FlowerManager.flowerRegistry.growFlower(
                        provider.getFlowerType(),
                        level,
                        this,
                        pos,
                        potentialFlowers
                )) {
                    return pos;
                }
            } else {
                // Legacy overload retained for compatibility.
                if (FlowerManager.flowerRegistry.growFlower(
                        provider.getFlowerType(),
                        level,
                        this,
                        pos
                )) {
                    return pos;
                }
            }
        }

        return null;
    }

    private static Vec3i getArea(
            IBeeGenome genome,
            IBeeModifier beeModifier
    ) {
        Vec3i genomeTerritory = genome.getTerritory();

        float housingModifier =
                beeModifier.getTerritoryModifier(genome, 1.0F);

        return VectUtil.scale(
                genomeTerritory,
                housingModifier * 3.0F
        );
    }
}

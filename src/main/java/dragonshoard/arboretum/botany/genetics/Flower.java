package dragonshoard.arboretum.botany.genetics;

import dragonshoard.arboretum.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.arboretum.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.arboretum.api.botany.genetics.IColorMix;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerColor;
import dragonshoard.arboretum.api.botany.genetics.IFlowerGenome;
import dragonshoard.arboretum.api.botany.genetics.IFlowerMutation;
import dragonshoard.arboretum.api.genetics.IChromosome;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.core.genetics.Chromosome;
import dragonshoard.arboretum.core.genetics.Individual;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class Flower extends Individual implements IFlower {

    private final IFlowerGenome genome;

    @Nullable
    private IFlowerGenome mate;

    private int age;
    private boolean wilting;
    private boolean flowered;

    public Flower(CompoundTag compound) {
        super(compound);

        age = compound.contains("Age") ? compound.getInt("Age") : 0;

        wilting = compound.contains("Wilt") && compound.getBoolean("Wilt");

        flowered = compound.contains("Flowered")
                ? compound.getBoolean("Flowered")
                : age > 0;

        if (compound.contains("Genome")) {
            genome = new FlowerGenome(compound.getCompound("Genome"));
        } else {
            genome = BotanyCore.getFlowerRoot().templateAsGenome(
                    BotanyCore.getFlowerRoot().getDefaultTemplate()
            );
        }

        if (compound.contains("Mate")) {
            mate = new FlowerGenome(compound.getCompound("Mate"));
        }
    }

    public Flower(IFlowerGenome genome, int age) {
        this.genome = genome;
        this.age = age;
        this.wilting = false;
        this.flowered = age > 0;
    }

    @Override
    public String getDisplayName() {
        IAlleleFlowerSpecies species = getGenome().getPrimary();
        return species.getAlleleName();
    }

    @Override
    public void addTooltip(List<String> list) {
        IAlleleFlowerSpecies primary = genome.getPrimary();
        IAlleleFlowerSpecies secondary = genome.getSecondary();

        if (!isPureBred(EnumFlowerChromosome.SPECIES)) {
            list.add(ChatFormatting.BLUE + Translator.translateToLocalFormatted(
                    "for.flowers.hybrid",
                    primary.getAlleleName(),
                    secondary.getAlleleName()
            ));
        }

        list.add(ChatFormatting.GOLD + Translator.translateToLocalFormatted(
                "item.botany.flower.age",
                getAge()
        ));

        list.add(ChatFormatting.GREEN + "T: "
                + getGenome().getPrimary().getTemperature()
                + " / " + getGenome().getToleranceTemperature());

        list.add(ChatFormatting.AQUA + "M: "
                + getGenome().getPrimary().getMoisture()
                + " / " + getGenome().getToleranceMoisture());

        list.add(ChatFormatting.AQUA + "pH: "
                + getGenome().getPrimary().getHumidity()
                + " / " + getGenome().getTolerancePH());

        list.add(ChatFormatting.GOLD + "Fert: "
                + getGenome().getFertility() + 'x');
    }

    @Override
    public String getIdent() {
        return getGenome().getPrimary().getUID();
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag compound) {
        super.writeToNBT(compound);

        compound.putInt("Age", age);
        compound.putBoolean("Wilt", wilting);
        compound.putBoolean("Flowered", flowered);

        CompoundTag compoundGenome = new CompoundTag();
        genome.writeToNBT(compoundGenome);
        compound.put("Genome", compoundGenome);

        if (mate != null) {
            CompoundTag compoundMate = new CompoundTag();
            mate.writeToNBT(compoundMate);
            compound.put("Mate", compoundMate);
        }

        return compound;
    }

    @Override
    public IFlowerGenome getGenome() {
        return genome;
    }

    @Override
    public void mate(IFlower other) {
        mate = new FlowerGenome(other.getGenome().getChromosomes());
    }

    @Override
    @Nullable
    public IFlowerGenome getMate() {
        return mate;
    }

    @Override
    public IFlower copy() {
        CompoundTag compound = new CompoundTag();
        writeToNBT(compound);
        return new Flower(compound);
    }

    @Override
    public int getAge() {
        return age;
    }

    @Override
    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public void age() {
        if (age < 15) {
            age++;
        }
    }

    @Override
    public int getMaxAge() {
        return getGenome().getLifespan();
    }

    @Override
    public boolean isWilted() {
        return wilting;
    }

    @Override
    public void setWilted(boolean wilted) {
        wilting = wilted;
    }

    @Override
    public boolean hasFlowered() {
        return flowered;
    }

    @Override
    public void setFlowered(boolean flowered) {
        this.flowered = flowered;
    }

    @Override
    public void removeMate() {
        mate = null;
    }

    @Override
    public IFlower getOffspring(Level level, BlockPos pos) {
        if (mate != null) {
            IChromosome[] chromosomes =
                    new IChromosome[genome.getChromosomes().length];

            IChromosome[] parentFirst =
                    mutateSpecies(level, pos, genome, mate);

            IChromosome[] parentSecond =
                    mutateSpecies(level, pos, mate, genome);

            for (int i = 0; i < parentFirst.length; ++i) {
                if (parentFirst[i] != null && parentSecond[i] != null) {
                    chromosomes[i] = Chromosome.inheritChromosome(
                            level.random,
                            parentFirst[i],
                            parentSecond[i]
                    );
                }
            }

            return new Flower(new FlowerGenome(chromosomes), 0);
        }

        CompoundTag compound = new CompoundTag();
        writeToNBT(compound);
        return new Flower(compound);
    }

    private IChromosome[] mutateSpecies(
            Level level,
            BlockPos pos,
            IFlowerGenome genomeFirst,
            IFlowerGenome genomeSecond
    ) {
        IChromosome[] parentFirst = genomeFirst.getChromosomes();
        IChromosome[] parentSecond = genomeSecond.getChromosomes();

        IAlleleFlowerSpecies alleleFirst;
        IAlleleFlowerSpecies alleleSecond;
        IFlowerGenome genome0;
        IFlowerGenome genome2;

        if (level.random.nextBoolean()) {
            alleleFirst = (IAlleleFlowerSpecies) parentFirst[
                    EnumFlowerChromosome.SPECIES.ordinal()
            ].getPrimaryAllele();

            alleleSecond = (IAlleleFlowerSpecies) parentSecond[
                    EnumFlowerChromosome.SPECIES.ordinal()
            ].getSecondaryAllele();

            genome0 = genomeFirst;
            genome2 = genomeSecond;
        } else {
            alleleFirst = (IAlleleFlowerSpecies) parentSecond[
                    EnumFlowerChromosome.SPECIES.ordinal()
            ].getPrimaryAllele();

            alleleSecond = (IAlleleFlowerSpecies) parentFirst[
                    EnumFlowerChromosome.SPECIES.ordinal()
            ].getSecondaryAllele();

            genome0 = genomeSecond;
            genome2 = genomeFirst;
        }

        IFlowerColor colorFirst = genome0.getPrimaryColor();
        IFlowerColor colorSecond = genome2.getPrimaryColor();

        if (colorFirst != colorSecond) {
            for (IColorMix mutation :
                    BotanyCore.getFlowerRoot().getColorMixes(true)) {

                if (mutation.isMutation(colorFirst, colorSecond)
                        && level.random.nextFloat() * 100.0F < mutation.getChance()) {

                    parentFirst[EnumFlowerChromosome.PRIMARY.ordinal()] =
                            new Chromosome(mutation.getResult().getAllele());
                }
            }
        }

        colorFirst = genome0.getSecondaryColor();
        colorSecond = genome2.getSecondaryColor();

        if (colorFirst != colorSecond) {
            for (IColorMix mutation :
                    BotanyCore.getFlowerRoot().getColorMixes(true)) {

                if (mutation.isMutation(colorFirst, colorSecond)
                        && level.random.nextFloat() * 100.0F < mutation.getChance()) {

                    parentFirst[EnumFlowerChromosome.SECONDARY.ordinal()] =
                            new Chromosome(mutation.getResult().getAllele());
                }
            }
        }

        colorFirst = genome0.getStemColor();
        colorSecond = genome2.getStemColor();

        if (colorFirst != colorSecond) {
            for (IColorMix mutation :
                    BotanyCore.getFlowerRoot().getColorMixes(true)) {

                if (mutation.isMutation(colorFirst, colorSecond)
                        && level.random.nextFloat() * 100.0F < mutation.getChance()) {

                    parentFirst[EnumFlowerChromosome.STEM.ordinal()] =
                            new Chromosome(mutation.getResult().getAllele());
                }
            }
        }

        IChromosome[] template = null;

        for (IFlowerMutation mutation :
                BotanyCore.getFlowerRoot().getMutations(false)) {

            if (mutation.getAllele0().equals(alleleFirst)
                    && mutation.getAllele1().equals(alleleSecond)) {

                float chance = mutation.getChance(
                        level,
                        pos,
                        alleleFirst,
                        alleleSecond,
                        genome0,
                        genome2
                );

                if (chance > 0.0F
                        && level.random.nextFloat() * 100.0F < chance) {

                    template = BotanyCore.getFlowerRoot()
                            .templateAsChromosomes(mutation.getTemplate());

                    break;
                }
            }
        }

        if (template != null) {
            parentFirst = template;
        }

        return parentFirst;
    }
}
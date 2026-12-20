package dragonshoard.arboretum.botany.genetics;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.botany.genetics.EnumFlowerChromosome;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerColor;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerStage;
import dragonshoard.arboretum.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.arboretum.api.botany.genetics.IBotanistTracker;
import dragonshoard.arboretum.api.botany.genetics.IColorMix;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerGenome;
import dragonshoard.arboretum.api.botany.genetics.IFlowerMutation;
import dragonshoard.arboretum.api.botany.genetics.IFlowerRoot;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlyzerPlugin;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import dragonshoard.arboretum.botany.modules.ModuleFlowers;
import dragonshoard.arboretum.botany.tile.TileEntityFlower;
import dragonshoard.arboretum.core.genetics.BreedingTracker;
import dragonshoard.arboretum.core.genetics.SpeciesRoot;
import dragonshoard.arboretum.core.genetics.alleles.AlleleHelper;
import dragonshoard.arboretum.core.genetics.alleles.EnumAllele;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class FlowerRoot extends SpeciesRoot implements IFlowerRoot {

    private static final String UID = "rootFlowers";

    private static int flowerSpeciesCount = -1;

    private static final ArrayList<IFlower> flowerTemplates = new ArrayList<>();
    private static final ArrayList<IFlowerMutation> flowerMutations = new ArrayList<>();
    private static final ArrayList<IColorMix> colourMixes = new ArrayList<>();

    private final Map<ItemStack, IFlower> conversions;

    public FlowerRoot() {
        conversions = new HashMap<>();
    }

    @Override
    public String getUID() {
        return UID;
    }

    @Override
    public int getSpeciesCount() {
        if (flowerSpeciesCount < 0) {
            flowerSpeciesCount = 0;

            for (Map.Entry<String, IAllele> entry :
                    AlleleManager.alleleRegistry.getRegisteredAlleles().entrySet()) {

                if (entry.getValue() instanceof IAlleleFlowerSpecies flowerSpecies
                        && flowerSpecies.isCounted()) {
                    flowerSpeciesCount++;
                }
            }
        }

        return flowerSpeciesCount;
    }

    @Override
    public boolean isMember(ItemStack stack) {
        return !stack.isEmpty() && getType(stack) != null;
    }

    @Override
    public boolean isMember(ItemStack stack, ISpeciesType type) {
        return getType(stack) == type;
    }

    @Override
    public boolean isMember(IIndividual individual) {
        return individual instanceof IFlower;
    }

    @Override
    public IAlyzerPlugin getAlyzerPlugin() {
        return FlowerAlyzerPlugin.INSTANCE;
    }

    @Override
    public ISpeciesType getIconType() {
        return EnumFlowerStage.FLOWER;
    }

    @Override
    @Nullable
    public EnumFlowerStage getType(ItemStack stack) {
        Item item = stack.getItem();

        if (ModuleFlowers.flowerItem == item) {
            return EnumFlowerStage.SEED;
        } else if (ModuleFlowers.pollen == item) {
            return EnumFlowerStage.POLLEN;
        } else if (ModuleFlowers.seed == item) {
            return EnumFlowerStage.SEED;
        }

        return null;
    }

    @Override
    public ItemStack getMemberStack(IIndividual flower, ISpeciesType type) {
        if (!isMember(flower)) {
            return ItemStack.EMPTY;
        }

        Item flowerItem = ModuleFlowers.flowerItem;

        if (type == EnumFlowerStage.SEED) {
            flowerItem = ModuleFlowers.seed;
        } else if (type == EnumFlowerStage.POLLEN) {
            flowerItem = ModuleFlowers.pollen;
        }

        if (flowerItem != ModuleFlowers.flowerItem) {
            ((IFlower) flower).setAge(0);
        }

        CompoundTag tag = flower.writeToNBT(new CompoundTag());

        ItemStack flowerStack = new ItemStack(flowerItem);
        flowerStack.setTag(tag);

        return flowerStack;
    }

    @Override
    @Nullable
    public IFlower getMember(ItemStack stack) {
        if (!isMember(stack)) {
            return null;
        }

        CompoundTag tag = stack.getTag();

        if (tag == null) {
            return null;
        }

        return new Flower(tag);
    }

    @Override
    public IFlower getFlower(IFlowerGenome genome) {
        return new Flower(genome, 2);
    }

    @Override
    public IFlowerGenome templateAsGenome(IAllele[] template) {
        return new FlowerGenome(templateAsChromosomes(template));
    }

    @Override
    public IFlowerGenome templateAsGenome(
            IAllele[] templateActive,
            IAllele[] templateInactive
    ) {
        return new FlowerGenome(
                templateAsChromosomes(templateActive, templateInactive)
        );
    }

    @Override
    public IFlower templateAsIndividual(IAllele[] template) {
        return new Flower(templateAsGenome(template), 2);
    }

    @Override
    public IFlower templateAsIndividual(
            IAllele[] templateActive,
            IAllele[] templateInactive
    ) {
        return new Flower(
                templateAsGenome(templateActive, templateInactive),
                2
        );
    }

    @Override
    public ArrayList<IFlower> getIndividualTemplates() {
        return flowerTemplates;
    }

    @Override
    public void registerTemplate(IAllele[] template) {
        registerTemplate(template[0].getUID(), template);
    }

    @Override
    public void registerTemplate(String identifier, IAllele[] template) {
        flowerTemplates.add(new Flower(templateAsGenome(template), 2));

        if (!speciesTemplates.containsKey(identifier)) {
            speciesTemplates.put(identifier, template);
        }
    }

    @Override
    public IAllele[] getTemplate(String identifier) {
        return speciesTemplates.get(identifier);
    }

    @Override
    public IAllele[] getDefaultTemplate() {
        IAllele[] alleles = new IAllele[EnumFlowerChromosome.values().length];

        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.SPECIES,
                FlowerDefinition.Poppy.getSpecies()
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.PRIMARY,
                EnumFlowerColor.Red.getFlowerColorAllele()
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.SECONDARY,
                EnumFlowerColor.Red.getFlowerColorAllele()
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.FERTILITY,
                EnumAllele.Fertility.NORMAL
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.TERRITORY,
                EnumAllele.Territory.AVERAGE
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.EFFECT,
                ModuleFlowers.alleleEffectNone
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.LIFESPAN,
                EnumAllele.Lifespan.NORMAL
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.TEMPERATURE_TOLERANCE,
                EnumAllele.Tolerance.NONE
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.HUMIDITY_TOLERANCE,
                EnumAllele.Tolerance.NONE
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.PH_TOLERANCE,
                EnumAllele.Tolerance.NONE
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.SAPPINESS,
                EnumAllele.Sappiness.AVERAGE
        );
        AlleleHelper.getInstance().set(
                alleles,
                EnumFlowerChromosome.STEM,
                EnumFlowerColor.Green.getFlowerColorAllele()
        );

        return alleles;
    }

    @Override
    public IAllele[] getRandomTemplate(Random rand) {
        return super.getRandomTemplate(rand);
    }

    @Override
    public ArrayList<IFlowerMutation> getMutations(boolean shuffle) {
        if (shuffle) {
            Collections.shuffle(flowerMutations);
        }

        return flowerMutations;
    }

    @Override
    public void registerMutation(IMutation mutation) {
        if (AlleleManager.alleleRegistry.isBlacklisted(
                mutation.getTemplate()[0].getUID())) {
            return;
        }

        if (AlleleManager.alleleRegistry.isBlacklisted(
                mutation.getAllele0().getUID())) {
            return;
        }

        if (AlleleManager.alleleRegistry.isBlacklisted(
                mutation.getAllele1().getUID())) {
            return;
        }

        flowerMutations.add((IFlowerMutation) mutation);
    }

    @Override
    public IBotanistTracker getBreedingTracker(
            Level level,
            @Nullable GameProfile player
    ) {
        String filename = "BotanistTracker."
                + (player == null ? "common" : player.getId());

        BotanistTracker tracker;

        if (level instanceof ServerLevel serverLevel) {
            tracker = serverLevel.getDataStorage().computeIfAbsent(
                    tag -> {
                        BotanistTracker loaded = new BotanistTracker(filename);
                        loaded.decodeFromNBT(tag);
                        return loaded;
                    },
                    () -> new BotanistTracker(filename),
                    filename
            );
        } else {
            tracker = BreedingTracker.getClientTracker(
                    filename,
                    BotanistTracker.class,
                    () -> new BotanistTracker(filename)
            );
        }

        tracker.setUsername(player);
        tracker.setWorld(level);

        return tracker;
    }

    @Override
    public IIndividual getMember(CompoundTag compound) {
        return new Flower(compound);
    }

    @Override
    public Class<IFlower> getMemberClass() {
        return IFlower.class;
    }

    @Override
    public IChromosomeType[] getKaryotype() {
        return EnumFlowerChromosome.values();
    }

    @Override
    public IChromosomeType getSpeciesChromosomeType() {
        return EnumFlowerChromosome.SPECIES;
    }

    @Override
    public void addConversion(ItemStack itemStack, IAllele[] template) {
        IFlower flower = getFlower(templateAsGenome(template));
        conversions.put(itemStack, flower);
    }

    @Override
    @Nullable
    public IFlower getConversion(ItemStack itemStack) {
        for (Map.Entry<ItemStack, IFlower> entry : conversions.entrySet()) {
            if (ItemStack.isSameItem(entry.getKey(), itemStack)) {
                return (IFlower) entry.getValue().copy();
            }
        }

        return null;
    }

    @Override
    public void registerColourMix(IColorMix colorMix) {
        colourMixes.add(colorMix);
    }

    @Override
    public Collection<IColorMix> getColorMixes(boolean shuffle) {
        if (shuffle) {
            Collections.shuffle(colourMixes);
        }

        return colourMixes;
    }

    @Override
    public boolean plant(
            Level level,
            BlockPos pos,
            IFlower flower,
            GameProfile owner
    ) {
        boolean placed = level.setBlock(
                pos,
                ModuleFlowers.flower.defaultBlockState(),
                3
        );

        if (!placed) {
            return false;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        BlockEntity below = level.getBlockEntity(pos.below());

        if (blockEntity instanceof TileEntityFlower tileFlower) {
            if (below instanceof TileEntityFlower belowFlower) {
                tileFlower.setSection(belowFlower.getSection());
            } else {
                tileFlower.create(flower, owner);
            }

            ModuleFlowers.flower.updateStateFromTile(level, pos, tileFlower);
        }

        tryGrowSection(level, pos);
        return true;
    }

    @Override
    public void tryGrowSection(Level level, BlockPos pos) {
        if (level.isClientSide) {
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (!(blockEntity instanceof TileEntityFlower tileFlower)) {
            return;
        }

        IFlower flower = tileFlower.getFlower();
        int section = tileFlower.getSection();

        if (flower == null
                || section >= flower.getGenome().getPrimary().getType().getSections() - 1
                || flower.getAge() <= 0) {
            return;
        }

        BlockPos abovePos = pos.above();
        BlockState blockAbove = level.getBlockState(abovePos);

        if (blockAbove.canBeReplaced()) {
            level.setBlock(
                    abovePos,
                    ModuleFlowers.flower.defaultBlockState(),
                    3
            );

            BlockEntity flowerAbove = level.getBlockEntity(abovePos);

            if (flowerAbove instanceof TileEntityFlower upperFlower) {
                upperFlower.setSection(section + 1);
                ModuleFlowers.flower.updateStateFromTile(level, abovePos, upperFlower);
            }
        }
    }

    @Override
    public void onGrowFromSeed(Level level, BlockPos pos) {
        tryGrowSection(level, pos);
    }
}
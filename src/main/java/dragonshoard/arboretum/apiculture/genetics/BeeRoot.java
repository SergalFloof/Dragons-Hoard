
package dragonshoard.arboretum.apiculture.genetics;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;

import com.mojang.authlib.GameProfile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.EnumBeeChromosome;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.arboretum.api.apiculture.IApiaristTracker;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeeMutation;
import dragonshoard.arboretum.api.apiculture.IBeeRoot;
import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import dragonshoard.arboretum.api.apiculture.IBeekeepingMode;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlyzerPlugin;
import dragonshoard.arboretum.api.genetics.IChromosome;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IDatabasePlugin;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import dragonshoard.arboretum.apiculture.BeeHousingListener;
import dragonshoard.arboretum.apiculture.BeeHousingModifier;
import dragonshoard.arboretum.apiculture.BeekeepingLogic;
import dragonshoard.arboretum.apiculture.ModuleApiculture;
import dragonshoard.arboretum.core.genetics.SpeciesRoot;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.core.util.Log;

public class BeeRoot extends SpeciesRoot implements IBeeRoot {

    private static int beeSpeciesCount = -1;

    private static final List<IBee> beeTemplates = new ArrayList<>();

    /**
     * List of possible mutations on species alleles.
     */
    private static final List<IBeeMutation> beeMutations = new ArrayList<>();

    public static final String UID = "rootBees";

    private final List<IBeekeepingMode> beekeepingModes = new ArrayList<>();

    @Nullable
    private static IBeekeepingMode activeBeekeepingMode;

    @Override
    public String getUID() {
        return UID;
    }

    @Override
    public Class<? extends IIndividual> getMemberClass() {
        return IBee.class;
    }

    @Override
    public int getSpeciesCount() {
        if (beeSpeciesCount < 0) {
            beeSpeciesCount = 0;

            for (Entry<String, IAllele> entry :
                    AlleleManager.alleleRegistry.getRegisteredAlleles().entrySet()) {

                if (entry.getValue() instanceof IAlleleBeeSpecies beeSpecies
                        && beeSpecies.isCounted()) {
                    beeSpeciesCount++;
                }
            }
        }

        return beeSpeciesCount;
    }

    @Override
    public boolean isMember(ItemStack stack) {
        return getType(stack) != null;
    }

    @Override
    public boolean isMember(ItemStack stack, ISpeciesType type) {
        return getType(stack) == type;
    }

    @Override
    public boolean isMember(IIndividual individual) {
        return individual instanceof IBee;
    }

    @Override
    public ItemStack getMemberStack(
            IIndividual individual,
            ISpeciesType type
    ) {
        Preconditions.checkArgument(
                individual instanceof IBee,
                "individual is not a bee"
        );
        Preconditions.checkArgument(
                type instanceof EnumBeeType,
                "type is not an EnumBeeType"
        );

        IBee bee = (IBee) individual;
        Item beeItem;

        switch ((EnumBeeType) type) {
            case QUEEN:
                beeItem = ItemRegistration.BEE_QUEEN_GE.get();

                // Ensure a queen is always mated.
                if (bee.getMate() == null) {
                    bee.mate(bee);
                }
                break;

            case PRINCESS:
                beeItem = ItemRegistration.BEE_PRINCESS_GE.get();
                break;

            case DRONE:
                beeItem = ItemRegistration.BEE_DRONE_GE.get();
                break;

            case LARVAE:
                beeItem = ItemRegistration.BEE_LARVAE_GE.get();
                break;

            default:
                throw new IllegalArgumentException(
                        "Cannot instantiate a bee of type " + type
                );
        }

        CompoundTag tag = bee.writeToNBT(new CompoundTag());

        ItemStack beeStack = new ItemStack(beeItem);
        beeStack.setTag(tag);

        return beeStack;
    }

    @Nullable
    @Override
    public EnumBeeType getType(ItemStack stack) {
        Item item = stack.getItem();

        if (ItemRegistration.BEE_DRONE_GE.get() == item) {
            return EnumBeeType.DRONE;
        } else if (ItemRegistration.BEE_PRINCESS_GE.get() == item) {
            return EnumBeeType.PRINCESS;
        } else if (ItemRegistration.BEE_QUEEN_GE.get() == item) {
            return EnumBeeType.QUEEN;
        } else if (ItemRegistration.BEE_LARVAE_GE.get() == item) {
            return EnumBeeType.LARVAE;
        }

        return null;
    }

    @Override
    public EnumBeeType getIconType() {
        return EnumBeeType.DRONE;
    }

    @Override
    public ISpeciesType[] getTypes() {
        return EnumBeeType.values();
    }

    @Override
    public ISpeciesType getTypeForMutation(int position) {
        switch (position) {
            case 0:
                return EnumBeeType.PRINCESS;
            case 1:
                return EnumBeeType.DRONE;
            case 2:
                return EnumBeeType.QUEEN;
            default:
                return getIconType();
        }
    }

    @Override
    public boolean isDrone(ItemStack stack) {
        return getType(stack) == EnumBeeType.DRONE;
    }

    @Override
    public boolean isMated(ItemStack stack) {
        if (getType(stack) != EnumBeeType.QUEEN) {
            return false;
        }

        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains("Mate");
    }

    @Nullable
    @Override
    public IBee getMember(ItemStack stack) {
        if (!isMember(stack)) {
            return null;
        }

        CompoundTag tag = stack.getTag();

        if (tag == null) {
            return null;
        }

        return new Bee(tag);
    }

    @Override
    public IBee getMember(CompoundTag compound) {
        return new Bee(compound);
    }

    @Override
    public IBee getBee(IBeeGenome genome) {
        return new Bee(genome);
    }

    @Override
    public IBee getBee(Level level, IBeeGenome genome, IBee mate) {
        return new Bee(genome, mate);
    }

    /* GENOME CONVERSIONS */

    @Override
    public IBeeGenome templateAsGenome(IAllele[] template) {
        IChromosome[] chromosomes = templateAsChromosomes(template);
        return new BeeGenome(chromosomes);
    }

    @Override
    public IBeeGenome templateAsGenome(
            IAllele[] templateActive,
            IAllele[] templateInactive
    ) {
        return new BeeGenome(
                templateAsChromosomes(templateActive, templateInactive)
        );
    }

    @Override
    public IBee templateAsIndividual(IAllele[] template) {
        return new Bee(templateAsGenome(template));
    }

    @Override
    public IBee templateAsIndividual(
            IAllele[] templateActive,
            IAllele[] templateInactive
    ) {
        return new Bee(
                templateAsGenome(templateActive, templateInactive)
        );
    }

    /* TEMPLATES */

    @Override
    public List<IBee> getIndividualTemplates() {
        return beeTemplates;
    }

    @Override
    public void registerTemplate(String identifier, IAllele[] template) {
        IBeeGenome beeGenome = templateAsGenome(template);
        IBee bee = new Bee(beeGenome);

        beeTemplates.add(bee);
        speciesTemplates.put(identifier, template);
    }

    @Override
    public IAllele[] getDefaultTemplate() {
        return BeeDefinition.FOREST.getTemplate();
    }

    /* MUTATIONS */

    @Override
    public List<IBeeMutation> getMutations(boolean shuffle) {
        if (shuffle) {
            Collections.shuffle(beeMutations);
        }

        return beeMutations;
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

        beeMutations.add((IBeeMutation) mutation);
    }

    /* BREEDING MODES */

    @Override
    public void resetBeekeepingMode() {
        activeBeekeepingMode = null;
    }

    @Override
    public List<IBeekeepingMode> getBeekeepingModes() {
        return beekeepingModes;
    }

    @Override
    public IBeekeepingMode getBeekeepingMode(Level level) {
        if (activeBeekeepingMode != null) {
            return activeBeekeepingMode;
        }

        // No beekeeping mode yet, retrieve the saved mode.
        IApiaristTracker tracker = getBreedingTracker(level, null);
        String modeName = tracker.getModeName();

        IBeekeepingMode mode = getBeekeepingMode(modeName);
        Preconditions.checkNotNull(mode);

        setBeekeepingMode(level, mode);

        Log.debug("Set beekeeping mode for a world to " + mode);

        return activeBeekeepingMode;
    }

    @Override
    public void registerBeekeepingMode(IBeekeepingMode mode) {
        beekeepingModes.add(mode);
    }

    @Override
    public void setBeekeepingMode(Level level, IBeekeepingMode mode) {
        Preconditions.checkNotNull(level);
        Preconditions.checkNotNull(mode);

        activeBeekeepingMode = mode;
        getBreedingTracker(level, null).setModeName(mode.getName());
    }

    @Nullable
    @Override
    public IBeekeepingMode getBeekeepingMode(String name) {
        for (IBeekeepingMode mode : beekeepingModes) {
            if (mode.getName().equals(name)
                    || mode.getName().equals(name.toLowerCase(Locale.ENGLISH))) {
                return mode;
            }
        }

        Log.debug(
                "Failed to find a beekeeping mode called '{}', reverting to fallback.",
                name
        );

        return beekeepingModes.isEmpty() ? null : beekeepingModes.get(0);
    }

    @Override
    public IApiaristTracker getBreedingTracker(
            Level level,
            @Nullable GameProfile player
    ) {
        String filename = "ApiaristTracker."
                + (player == null ? "common" : player.getId());

        ApiaristTracker tracker;
        if (level instanceof ServerLevel serverLevel) {
            tracker = serverLevel.getDataStorage().computeIfAbsent(
                tag -> {
                    ApiaristTracker loaded = new ApiaristTracker(filename);
                    loaded.decodeFromNBT(tag);
                    return loaded;
                },
                () -> new ApiaristTracker(filename),
                filename
            );
        } else {
            tracker = dragonshoard.arboretum.core.genetics.BreedingTracker.getClientTracker(
                    filename,
                    ApiaristTracker.class,
                    () -> new ApiaristTracker(filename)
            );
        }

        tracker.setUsername(player);
        tracker.setWorld(level);

        return tracker;
    }

    @Override
    public IBeekeepingLogic createBeekeepingLogic(IBeeHousing housing) {
        return new BeekeepingLogic(housing);
    }

    @Override
    public IBeeModifier createBeeHousingModifier(IBeeHousing housing) {
        return new BeeHousingModifier(housing);
    }

    @Override
    public IBeeListener createBeeHousingListener(IBeeHousing housing) {
        return new BeeHousingListener(housing);
    }

    @Override
    public IChromosomeType[] getKaryotype() {
        return EnumBeeChromosome.values();
    }

    @Override
    public IChromosomeType getSpeciesChromosomeType() {
        return EnumBeeChromosome.SPECIES;
    }

    @Override
    public IAlyzerPlugin getAlyzerPlugin() {
        return BeeAlyzerPlugin.INSTANCE;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public IDatabasePlugin getSpeciesPlugin() {
        return BeePlugin.INSTANCE;
    }
}

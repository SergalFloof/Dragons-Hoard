package dragonshoard.arboretum.core.inventory;

import com.google.common.collect.ImmutableSet;

import dragonshoard.arboretum.api.core.IErrorSource;
import dragonshoard.arboretum.api.core.IErrorState;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemInventoryAlyzer extends ItemInventory implements IErrorSource {

    public static final int SLOT_ENERGY = 0;
    public static final int SLOT_SPECIMEN = 1;
    public static final int SLOT_ANALYZE_1 = 2;
    public static final int SLOT_ANALYZE_2 = 3;
    public static final int SLOT_ANALYZE_3 = 4;
    public static final int SLOT_ANALYZE_4 = 5;
    public static final int SLOT_ANALYZE_5 = 6;

    public ItemInventoryAlyzer(Player player, ItemStack itemStack) {
        super(player, 7, itemStack);
    }

    public static boolean isAlyzingFuel(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            Item item = itemStack.getItem();

            return ItemRegistration.HONEY_DROP.get() == item
                    || ItemRegistration.HONEYDEW.get() == item;
        }

        return false;
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (slotIndex == SLOT_ENERGY) {
            return isAlyzingFuel(itemStack);
        }

        // Only allow one specimen slot to be occupied at a time.
        if (hasSpecimen() && getItem(slotIndex).isEmpty()) {
            return false;
        }

        ItemStack geneticEquivalent =
                GeneticsUtil.convertToGeneticEquivalent(itemStack);

        ISpeciesRoot speciesRoot =
                AlleleManager.alleleRegistry.getSpeciesRoot(geneticEquivalent);

        if (speciesRoot == null) {
            return false;
        }

        if (slotIndex == SLOT_SPECIMEN) {
            return true;
        }

        IIndividual individual = speciesRoot.getMember(geneticEquivalent);
        return individual != null && individual.isAnalyzed();
    }

    @Override
    public void setItem(int index, ItemStack itemStack) {
        super.setItem(index, itemStack);

        if (index == SLOT_SPECIMEN) {
            analyzeSpecimen(itemStack);
        } else if (index == SLOT_ENERGY && isAlyzingFuel(itemStack)) {
            // A specimen may have been inserted before its honey fuel.
            // Retry analysis as soon as valid fuel becomes available.
            analyzeSpecimen(getItem(SLOT_SPECIMEN));
        }
    }

    private void analyzeSpecimen(ItemStack specimen) {
        // Analysis accesses server-side breeding trackers and must not run during client-side slot prediction.
        if (player.level().isClientSide || specimen.isEmpty()) {
            return;
        }

        ItemStack convertedSpecimen =
                GeneticsUtil.convertToGeneticEquivalent(specimen);

        if (!ItemStack.isSameItemSameTags(specimen, convertedSpecimen)) {
            setItem(SLOT_SPECIMEN, convertedSpecimen);
            specimen = convertedSpecimen;
        }

        ISpeciesRoot speciesRoot =
                AlleleManager.alleleRegistry.getSpeciesRoot(specimen);

        // No species root, so there is nothing to analyze.
        if (speciesRoot == null) {
            return;
        }

        IIndividual individual = speciesRoot.getMember(specimen);

        if (individual != null && !individual.isAnalyzed()) {
            boolean requiresEnergy =
                    ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE);

            if (requiresEnergy && !isAlyzingFuel(getItem(SLOT_ENERGY))) {
                return;
            }

            if (individual.analyze()) {
                IBreedingTracker breedingTracker =
                        speciesRoot.getBreedingTracker(
                                player.level(),
                                player.getGameProfile()
                        );

                breedingTracker.registerSpecies(
                        individual.getGenome().getPrimary()
                );
                breedingTracker.registerSpecies(
                        individual.getGenome().getSecondary()
                );

                CompoundTag individualTag = new CompoundTag();
                individual.writeToNBT(individualTag);
                specimen.setTag(individualTag);

                if (requiresEnergy) {
                    removeItem(SLOT_ENERGY, 1);
                }
            }
        }

        setItem(SLOT_ANALYZE_1, specimen);
        setItem(SLOT_SPECIMEN, ItemStack.EMPTY);
    }

    @Override
    public final ImmutableSet<IErrorState> getErrorStates() {
        ImmutableSet.Builder<IErrorState> errorStates =
                ImmutableSet.builder();

        if (!hasSpecimen()) {
            errorStates.add(EnumErrorCode.NO_SPECIMEN);
        } else {
            ISpeciesRoot speciesRoot =
                    AlleleManager.alleleRegistry.getSpeciesRoot(getSpecimen());

            if (speciesRoot != null
                    && !isAlyzingFuel(getItem(SLOT_ENERGY))) {
                errorStates.add(EnumErrorCode.NO_HONEY);
            }
        }

        return errorStates.build();
    }

    public ItemStack getSpecimen() {
        for (int i = SLOT_SPECIMEN; i <= SLOT_ANALYZE_5; i++) {
            ItemStack itemStack = getItem(i);

            if (!itemStack.isEmpty()) {
                return itemStack;
            }
        }

        return ItemStack.EMPTY;
    }

    public boolean hasSpecimen() {
        return !getSpecimen().isEmpty();
    }

    @Override
    protected void onWriteNBT(CompoundTag nbt) {
        ItemStack energy = getItem(SLOT_ENERGY);
        int amount = energy.isEmpty() ? 0 : energy.getCount();

        nbt.putInt("Charges", amount);
    }
}
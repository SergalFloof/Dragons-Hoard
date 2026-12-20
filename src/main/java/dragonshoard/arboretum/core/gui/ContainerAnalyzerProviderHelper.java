
package dragonshoard.arboretum.core.gui;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.gui.slots.SlotAnalyzer;
import dragonshoard.arboretum.core.gui.slots.SlotLockable;
import dragonshoard.arboretum.core.inventory.ItemInventoryAlyzer;
import dragonshoard.arboretum.core.utils.GeneticsUtil;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerAnalyzerProviderHelper {
    private final Player player;
    private final ContainerForestry container;

    @Nullable
    private final ItemInventoryAlyzer alyzerInventory;

    public ContainerAnalyzerProviderHelper(
            ContainerForestry container,
            Inventory playerInventory
    ) {
        this.player = playerInventory.player;
        this.container = container;

        ItemInventoryAlyzer foundInventory = null;

        // Find the portable analyzer in the player's inventory.
        for (int i = 0; i < playerInventory.getContainerSize(); i++) {
            ItemStack stack = playerInventory.getItem(i);

            if (stack.isEmpty()
                    || stack.getItem() != ModuleCore.getItems().portableAlyzer) {
                continue;
            }

            foundInventory = new ItemInventoryAlyzer(player, stack);

            Slot playerSlot = container.findMenuSlot(playerInventory, i);

            if (playerSlot instanceof SlotLockable lockable) {
                lockable.lock();
            }

            break;
        }

        this.alyzerInventory = foundInventory;

        // Add the analyzer's energy slot to this menu.
        if (foundInventory != null) {
            container.addForestrySlot(
                    new SlotAnalyzer(
                            foundInventory,
                            ItemInventoryAlyzer.SLOT_ENERGY,
                            -110,
                            20
                    )
            );
        }
    }

    @Nullable
    public Slot getAnalyzerSlot() {
        if (alyzerInventory == null) {
            return null;
        }

        return container.findMenuSlot(alyzerInventory, 0);
    }

    public void analyzeSpecimen(int selectedSlot) {
        if (selectedSlot < 0 || alyzerInventory == null) {
            return;
        }

        // The selected index refers to a Forestry slot, after the player
        // inventory slots in the menu.
        int menuSlotIndex = ContainerForestry.PLAYER_INV_SLOTS + selectedSlot;

        if (menuSlotIndex < ContainerForestry.PLAYER_INV_SLOTS
                || menuSlotIndex >= container.getForestrySlotCount()) {
            return;
        }

        Slot specimenSlot = container.getForestrySlot(selectedSlot);
        ItemStack specimen = specimenSlot.getItem();

        if (specimen.isEmpty()) {
            return;
        }

        ItemStack convertedSpecimen =
                GeneticsUtil.convertToGeneticEquivalent(specimen);

        if (!ItemStack.isSameItemSameTags(specimen, convertedSpecimen)) {
            specimenSlot.set(convertedSpecimen);
            specimen = convertedSpecimen;
        }

        ISpeciesRoot speciesRoot =
                AlleleManager.alleleRegistry.getSpeciesRoot(specimen);

        if (speciesRoot == null) {
            return;
        }

        IIndividual individual = speciesRoot.getMember(specimen);

        if (individual == null || individual.isAnalyzed()) {
            return;
        }

        boolean requiresEnergy =
                ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE);

        ItemStack energyStack =
                alyzerInventory.getItem(ItemInventoryAlyzer.SLOT_ENERGY);

        if (requiresEnergy
                && !ItemInventoryAlyzer.isAlyzingFuel(energyStack)) {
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

            ItemStack analyzedSpecimen = specimen.copy();
            analyzedSpecimen.setTag(individualTag);
            specimenSlot.set(analyzedSpecimen);

            if (requiresEnergy) {
                alyzerInventory.removeItem(
                        ItemInventoryAlyzer.SLOT_ENERGY,
                        1
                );
            }
        }
    }

    @Nullable
    private Slot findSlot(Container inventory, int inventoryIndex) {
        return container.findMenuSlot(inventory, inventoryIndex);
    }
}

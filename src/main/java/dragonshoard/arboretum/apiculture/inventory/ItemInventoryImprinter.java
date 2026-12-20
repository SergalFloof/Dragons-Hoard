
package dragonshoard.arboretum.apiculture.inventory;

import java.util.List;
import java.util.Map;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeRoot;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.apiculture.genetics.Bee;
import dragonshoard.arboretum.core.inventory.ItemInventory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ItemInventoryImprinter extends ItemInventory {

    private static final int SPECIMEN_SLOT = 0;
    private static final int IMPRINTED_SLOT = 1;

    private int primaryIndex = 0;
    private int secondaryIndex = 0;

    public ItemInventoryImprinter(Player player, ItemStack itemStack) {
        super(player, 2, itemStack);
    }

    public void advancePrimary() {
        if (primaryIndex < BeeManager.beeRoot.getIndividualTemplates().size() - 1) {
            primaryIndex++;
        } else {
            primaryIndex = 0;
        }
    }

    public void advanceSecondary() {
        if (secondaryIndex < BeeManager.beeRoot.getIndividualTemplates().size() - 1) {
            secondaryIndex++;
        } else {
            secondaryIndex = 0;
        }
    }

    public void regressPrimary() {
        if (primaryIndex > 0) {
            primaryIndex--;
        } else {
            primaryIndex = BeeManager.beeRoot.getIndividualTemplates().size() - 1;
        }
    }

    public void regressSecondary() {
        if (secondaryIndex > 0) {
            secondaryIndex--;
        } else {
            secondaryIndex = BeeManager.beeRoot.getIndividualTemplates().size() - 1;
        }
    }

    public IAlleleBeeSpecies getPrimary() {
        return BeeManager.beeRoot.getIndividualTemplates()
                .get(primaryIndex)
                .getGenome()
                .getPrimary();
    }

    public IAlleleBeeSpecies getSecondary() {
        return BeeManager.beeRoot.getIndividualTemplates()
                .get(secondaryIndex)
                .getGenome()
                .getPrimary();
    }

    public IBee getSelectedBee() {
        IBeeRoot beeRoot = BeeManager.beeRoot;

        List<IBee> individualTemplates = beeRoot.getIndividualTemplates();
        Map<String, IAllele[]> genomeTemplates = beeRoot.getGenomeTemplates();

        IAllele[] templateActive =
                genomeTemplates.get(individualTemplates.get(primaryIndex).getIdent());

        IAllele[] templateInactive =
                genomeTemplates.get(individualTemplates.get(secondaryIndex).getIdent());

        IBeeGenome genome =
                beeRoot.templateAsGenome(templateActive, templateInactive);

        return new Bee(genome);
    }

    public int getPrimaryIndex() {
        return primaryIndex;
    }

    public int getSecondaryIndex() {
        return secondaryIndex;
    }

    public void setPrimaryIndex(int index) {
        primaryIndex = index;
    }

    public void setSecondaryIndex(int index) {
        secondaryIndex = index;
    }

    @Override
    public void onSlotClick(int slotIndex, Player player) {
        ItemStack specimen = getItem(SPECIMEN_SLOT);

        if (specimen.isEmpty()) {
            return;
        }

        // Only imprint bees.
        if (!BeeManager.beeRoot.isMember(specimen)) {
            return;
        }

        // The output slot must be empty.
        if (!getItem(IMPRINTED_SLOT).isEmpty()) {
            return;
        }

        IBee imprint = getSelectedBee();

        CompoundTag tag = new CompoundTag();
        imprint.writeToNBT(tag);
        specimen.setTag(tag);

        setItem(IMPRINTED_SLOT, specimen);
        setItem(SPECIMEN_SLOT, ItemStack.EMPTY);
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        return BeeManager.beeRoot.isMember(itemStack);
    }
}

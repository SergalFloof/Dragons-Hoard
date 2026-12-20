
package dragonshoard.arboretum.apiculture.inventory;

import com.google.common.collect.ImmutableSet;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.core.IErrorSource;
import dragonshoard.arboretum.api.core.IErrorState;
import dragonshoard.arboretum.apiculture.ModuleApiculture;
import dragonshoard.arboretum.apiculture.items.HabitatLocatorLogic;
import dragonshoard.arboretum.apiculture.items.ItemHabitatLocator;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.inventory.ItemInventory;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;

import java.util.Set;

public class ItemInventoryHabitatLocator extends ItemInventory implements IErrorSource {

    private static final int SLOT_ENERGY = 2;
    private static final int SLOT_SPECIMEN = 0;
    private static final int SLOT_ANALYZED = 1;

    private final HabitatLocatorLogic locatorLogic;

    public ItemInventoryHabitatLocator(Player player, ItemStack itemStack) {
        super(player, 3, itemStack);

        ItemHabitatLocator habitatLocator =
                (ItemHabitatLocator) itemStack.getItem();

        this.locatorLogic = habitatLocator.getLocatorLogic();
    }

    private static boolean isEnergy(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }

        Item item = itemStack.getItem();

        return ItemRegistration.HONEY_DROP.get() == item
                || ItemRegistration.HONEYDEW.get() == item;
    }

    @Override
    public void onSlotClick(int slotIndex, Player player) {
        if (!getItem(SLOT_ANALYZED).isEmpty()) {
            if (locatorLogic.isBiomeFound()) {
                return;
            }
        } else if (!getItem(SLOT_SPECIMEN).isEmpty()) {
            if (!isEnergy(getItem(SLOT_ENERGY))) {
                return;
            }

            // Consume one energy item.
            removeItem(SLOT_ENERGY, 1);

            setItem(SLOT_ANALYZED, getItem(SLOT_SPECIMEN));
            setItem(SLOT_SPECIMEN, ItemStack.EMPTY);
        }

        ItemStack analyzed = getItem(SLOT_ANALYZED);
        IBee bee = BeeManager.beeRoot.getMember(analyzed);

        if (bee != null) {
            locatorLogic.startBiomeSearch(bee, player);
        }
    }

    public Set<Biome> getBiomesToSearch() {
        return locatorLogic.getTargetBiomes();
    
    }

    @Override
    public ImmutableSet<IErrorState> getErrorStates() {
        if (!getItem(SLOT_ANALYZED).isEmpty()) {
            return ImmutableSet.of();
        }

        ImmutableSet.Builder<IErrorState> errorStates =
                ImmutableSet.builder();

        ItemStack specimen = getItem(SLOT_SPECIMEN);

        if (!BeeManager.beeRoot.isMember(specimen)) {
            errorStates.add(EnumErrorCode.NO_SPECIMEN);
        }

        if (!isEnergy(getItem(SLOT_ENERGY))) {
            errorStates.add(EnumErrorCode.NO_HONEY);
        }

        return errorStates.build();
    }

    @Override
    public boolean canSlotAccept(int slotIndex, ItemStack itemStack) {
        if (slotIndex == SLOT_ENERGY) {
            return isEnergy(itemStack);
        } else if (slotIndex == SLOT_SPECIMEN) {
            return BeeManager.beeRoot.isMember(itemStack);
        }

        return false;
    }
}

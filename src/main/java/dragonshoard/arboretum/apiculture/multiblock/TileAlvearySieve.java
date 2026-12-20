package dragonshoard.arboretum.apiculture.multiblock;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import dragonshoard.arboretum.api.apiculture.DefaultBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.arboriculture.EnumGermlingType;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.multiblock.IAlvearyComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import dragonshoard.arboretum.apiculture.inventory.InventoryAlvearySieve;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.core.inventory.watchers.ISlotPickupWatcher;

public class TileAlvearySieve extends TileAlveary
        implements IAlvearyComponent.BeeListener,
        IMultiblockComponent.HasInventory {

    private final IBeeListener beeListener;
    private final InventoryAlvearySieve inventory;

    public TileAlvearySieve(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {
        super(type, pos, state, BlockAlvearyType.SIEVE);

        this.inventory = new InventoryAlvearySieve(this);
        this.beeListener = new AlvearySieveBeeListener(inventory);
    }

    @Override
    public IInventoryAdapter getInternalInventory() {
        return inventory;
    }

    public ISlotPickupWatcher getCrafter() {
        return inventory;
    }

    @Override
    public IBeeListener getBeeListener() {
        return beeListener;
    }

    /*
     * GUI methods are temporary placeholders.
     * They need to be connected to the registered MenuType
     * and MenuScreens for the sieve.
     */

    @Nullable
    @Override
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        return null;
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return null;
    }

    static class AlvearySieveBeeListener extends DefaultBeeListener {

        private final InventoryAlvearySieve inventory;

        public AlvearySieveBeeListener(InventoryAlvearySieve inventory) {
            this.inventory = inventory;
        }

        @Override
        public boolean onPollenRetrieved(IIndividual pollen) {
            if (!inventory.canStorePollen()) {
                return false;
            }

            ISpeciesRoot speciesRoot =
                    AlleleManager.alleleRegistry.getSpeciesRoot(pollen);

            if (speciesRoot == null) {
                return false;
            }

            ItemStack pollenStack =
                    speciesRoot.getMemberStack(pollen, EnumGermlingType.POLLEN);

            if (pollenStack.isEmpty()) {
                return false;
            }

            inventory.storePollenStack(pollenStack);
            return true;
        }
    }
}
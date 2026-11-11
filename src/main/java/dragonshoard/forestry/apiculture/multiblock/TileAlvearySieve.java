package forestry.apiculture.multiblock;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import forestry.api.apiculture.DefaultBeeListener;
import forestry.api.apiculture.IBeeListener;
import forestry.api.arboriculture.EnumGermlingType;
import forestry.api.genetics.AlleleManager;
import forestry.api.genetics.IIndividual;
import forestry.api.genetics.ISpeciesRoot;
import forestry.api.multiblock.IAlvearyComponent;
import forestry.api.multiblock.IMultiblockComponent;
import forestry.apiculture.blocks.BlockAlvearyType;
import forestry.apiculture.inventory.InventoryAlvearySieve;
import forestry.core.inventory.IInventoryAdapter;
import forestry.core.inventory.watchers.ISlotPickupWatcher;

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
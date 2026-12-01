package dragonshoard.forestry.apiculture.multiblock;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.apiculture.DefaultBeeListener;
import dragonshoard.forestry.api.apiculture.DefaultBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.multiblock.IAlvearyComponent;
import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.apiculture.blocks.BlockAlvearyType;
import dragonshoard.forestry.apiculture.inventory.AlvearyMutationHandler;
import dragonshoard.forestry.apiculture.inventory.InventoryAlvearyMutator;
import dragonshoard.forestry.core.inventory.IInventoryAdapter;

public class TileAlvearyMutator extends TileAlveary
        implements IAlvearyComponent.BeeModifier,
        IAlvearyComponent.BeeListener,
        IMultiblockComponent.HasInventory {

    private final InventoryAlvearyMutator inventory;
    private final IBeeModifier beeModifier;
    private final IBeeListener beeListener;

    public TileAlvearyMutator(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {
        super(type, pos, state, BlockAlvearyType.MUTATOR);

        this.inventory = new InventoryAlvearyMutator(this);
        this.beeModifier = new MutatorBeeModifier(inventory);
        this.beeListener = new MutatorBeeListener(inventory);
    }

    @Override
    public IInventoryAdapter getInternalInventory() {
        return inventory;
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return beeModifier;
    }

    @Override
    public IBeeListener getBeeListener() {
        return beeListener;
    }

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

    private static class MutatorBeeModifier extends DefaultBeeModifier {

        private final InventoryAlvearyMutator inventory;

        private MutatorBeeModifier(InventoryAlvearyMutator inventory) {
            this.inventory = inventory;
        }

        @Override
        public float getMutationModifier(
                IBeeGenome genome,
                IBeeGenome mate,
                float currentModifier) {

            ItemStack mutagen = inventory.getStackInSlot(
                    InventoryAlvearyMutator.SLOT_MUTATOR);

            float multiplier =
                    AlvearyMutationHandler.getMutationMult(mutagen);

            return Math.min(multiplier * currentModifier, 15.0F);
        }
    }

    private static class MutatorBeeListener extends DefaultBeeListener {

        private final InventoryAlvearyMutator inventory;

        private MutatorBeeListener(InventoryAlvearyMutator inventory) {
            this.inventory = inventory;
        }

        @Override
        public void onQueenDeath() {
            inventory.decrStackSize(
                    InventoryAlvearyMutator.SLOT_MUTATOR, 1);
        }
    }
}
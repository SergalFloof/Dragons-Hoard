package dragonshoard.arboretum.apiculture.multiblock;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.DefaultBeeListener;
import dragonshoard.arboretum.api.apiculture.DefaultBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.multiblock.IAlvearyComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyMutator;
import dragonshoard.arboretum.apiculture.gui.GuiAlvearyMutator;
import dragonshoard.arboretum.apiculture.inventory.AlvearyMutationHandler;
import dragonshoard.arboretum.apiculture.inventory.InventoryAlvearyMutator;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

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
    @OnlyIn(Dist.CLIENT)
    public AbstractContainerScreen<?> getGui(Player player, int data) {
    	ContainerAlvearyMutator container = new ContainerAlvearyMutator(
                MenuRegistry.ALVEARY_MUTATOR.get(),
                player.containerMenu.containerId,
                player.getInventory(),
                this
        );

        return new GuiAlvearyMutator(
                player.getInventory(),
                this,
                container
        );
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return getContainer(player, player.containerMenu.containerId, data);
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            int containerId,
            int data) {

        return new ContainerAlvearyMutator(
                MenuRegistry.ALVEARY_MUTATOR.get(),
                containerId,
                player.getInventory(),
                this
        );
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
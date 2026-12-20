
package dragonshoard.arboretum.apiculture.multiblock;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.DefaultBeeListener;
import dragonshoard.arboretum.api.apiculture.DefaultBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.multiblock.IAlvearyComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyHatchery;
import dragonshoard.arboretum.apiculture.gui.GuiAlvearyHatchery;
import dragonshoard.arboretum.apiculture.inventory.InventoryAlvearyHatchery;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.machines.transfer.TransferRequest;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

public class TileAlvearyHatchery extends TileAlveary
        implements IAlvearyComponent.Active,
        IAlvearyComponent.BeeModifier,
        IAlvearyComponent.BeeListener,
        IMultiblockComponent.HasInventory {

    private final InventoryAlvearyHatchery inventory;

    private static final IBeeModifier BEE_MODIFIER =
            new DefaultBeeModifier();

    private static final IBeeListener BEE_LISTENER =
            new DefaultBeeListener();

    public TileAlvearyHatchery(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {

        super(type, pos, state, BlockAlvearyType.HATCHERY);

        this.inventory = new InventoryAlvearyHatchery(this);
    }

    @Override
    public IInventoryAdapter getInternalInventory() {
        return inventory;
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return BEE_MODIFIER;
    }

    @Override
    public IBeeListener getBeeListener() {
        return BEE_LISTENER;
    }

    @Override
    public void updateServer(int tickCount) {
        Level level = getLevel();

        if (level == null || level.isClientSide) {
            return;
        }

        if (level.random.nextInt(2400) != 0) {
            return;
        }

        var controller = getMultiblockLogic().getController();

        if (controller == null || controller.getErrorLogic().hasErrors()) {
            return;
        }

        ItemStack queenStack = controller.getBeeInventory().getQueen();

        if (queenStack.isEmpty()) {
            return;
        }

        IBee queen = BeeManager.beeRoot.getMember(queenStack);

        if (queen == null) {
            return;
        }

        ItemStack larvae = BeeManager.beeRoot.getMemberStack(
                BeeManager.beeRoot.getBee(queen.getGenome()),
                dragonshoard.arboretum.api.apiculture.EnumBeeType.LARVAE
        );

        if (!larvae.isEmpty()) {
            new TransferRequest(larvae, inventory).transfer(null, true);
        }
    }

    @Override
    public void updateClient(int tickCount) {
        // No client-side updates are required.
    }

    @Nullable
    @Override
    @OnlyIn(Dist.CLIENT)
    public AbstractContainerScreen<?> getGui(Player player, int data) {
    	ContainerAlvearyHatchery container = new ContainerAlvearyHatchery(
    	        MenuRegistry.ALVEARY_HATCHERY.get(),
    	        player.containerMenu.containerId,
    	        player.getInventory(),
    	        this
    	);

        return new GuiAlvearyHatchery(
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

        return new ContainerAlvearyHatchery(
                MenuRegistry.ALVEARY_HATCHERY.get(),
                containerId,
                player.getInventory(),
                this
        );
    }
}

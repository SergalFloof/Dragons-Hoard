
package dragonshoard.arboretum.core.gui;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.IFluidTank;

import java.util.List;

import dragonshoard.arboretum.core.circuits.ISocketable;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;

public abstract class ContainerLiquidTanksSocketed<
        T extends BlockEntity & ILiquidTankTile & ISocketable>
        extends ContainerTile<T>
        implements IContainerSocketed, IContainerLiquidTanks {

    private final ContainerSocketedHelper<T> socketedHelper;
    private final ContainerLiquidTanksHelper<T> tanksHelper;

    protected ContainerLiquidTanksSocketed(
            MenuType<?> menuType,
            int containerId,
            T tile,
            Player player,
            int xInv,
            int yInv
    ) {
        super(menuType, containerId, tile, player.getInventory(), xInv, yInv);

        this.socketedHelper = new ContainerSocketedHelper<>(tile);
        this.tanksHelper = new ContainerLiquidTanksHelper<>(tile);
    }

    /* IContainerLiquidTanks */

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handlePipetteClickClient(int slot, Player player) {
        tanksHelper.handlePipetteClickClient(slot, player);
    }

    @Override
    public void handlePipetteClick(int slot, ServerPlayer player) {
        tanksHelper.handlePipetteClick(slot, player);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        tile.getTankManager().sendTankUpdate(this, List.<DataSlot>of());
    }

    @Override
    public void addSlotListener(ContainerListener listener) {
        super.addSlotListener(listener);
        tile.getTankManager().containerAdded(this);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        tile.getTankManager().containerRemoved(this);
    }

    @Override
    public IFluidTank getTank(int slot) {
        return tile.getTankManager().getTank(slot);
    }

    /* IContainerSocketed */

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleChipsetClick(int slot) {
        socketedHelper.handleChipsetClick(slot);
    }

    @Override
    public void handleChipsetClickServer(
            int slot,
            ServerPlayer player,
            ItemStack itemStack
    ) {
        socketedHelper.handleChipsetClickServer(slot, player, itemStack);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleSolderingIronClick(int slot) {
        socketedHelper.handleSolderingIronClick(slot);
    }

    @Override
    public void handleSolderingIronClickServer(
            int slot,
            ServerPlayer player,
            ItemStack itemStack
    ) {
        socketedHelper.handleSolderingIronClickServer(
                slot,
                player,
                itemStack
        );
    }
}

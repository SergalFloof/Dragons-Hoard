package dragonshoard.arboretum.core.gui;

import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.fluids.IFluidTank;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class ContainerLiquidTanks<T extends net.minecraft.world.level.block.entity.BlockEntity & ILiquidTankTile>
        extends ContainerTile<T> implements IContainerLiquidTanks {

    private final ContainerLiquidTanksHelper<T> helper;

    protected ContainerLiquidTanks(
            MenuType<?> menuType,
            int containerId,
            T tile,
            Inventory playerInventory,
            int xInv,
            int yInv
    ) {
        super(menuType, containerId, tile, playerInventory, xInv, yInv);
        this.helper = new ContainerLiquidTanksHelper<>(tile);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handlePipetteClickClient(int slot, Player player) {
        helper.handlePipetteClickClient(slot, player);
    }

    @Override
    public void handlePipetteClick(int slot, ServerPlayer serverPlayer) {
        helper.handlePipetteClick(slot, serverPlayer);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        tile.getTankManager().sendTankUpdate(this, java.util.List.of());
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
}
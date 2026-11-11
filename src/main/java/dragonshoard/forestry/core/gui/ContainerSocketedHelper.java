
package dragonshoard.forestry.core.gui;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.ICircuitBoard;
import dragonshoard.forestry.core.circuits.ISocketable;
import dragonshoard.forestry.core.circuits.ISolderingIron;
import dragonshoard.forestry.core.network.packets.PacketChipsetClick;
import dragonshoard.forestry.core.network.packets.PacketSocketUpdate;
import dragonshoard.forestry.core.network.packets.PacketSolderingIronClick;
import dragonshoard.forestry.core.utils.InventoryUtil;
import dragonshoard.forestry.core.utils.NetworkUtil;

public class ContainerSocketedHelper<T extends BlockEntity & ISocketable>
        implements IContainerSocketed {

    private final T tile;

    public ContainerSocketedHelper(T tile) {
        this.tile = tile;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleChipsetClick(int slot) {
        NetworkUtil.sendToServer(new PacketChipsetClick(slot));
    }

    @Override
    public void handleChipsetClickServer(
            int slot,
            ServerPlayer player,
            ItemStack itemStack
    ) {
        if (!tile.getSocket(slot).isEmpty()) {
            return;
        }

        if (!ChipsetManager.circuitRegistry.isChipset(itemStack)) {
            return;
        }

        ICircuitBoard circuitBoard =
                ChipsetManager.circuitRegistry.getCircuitBoard(itemStack);

        if (circuitBoard == null) {
            return;
        }

        if (!tile.getSocketType().equals(circuitBoard.getSocketType())) {
            return;
        }

        ItemStack toSocket = itemStack.copy();
        toSocket.setCount(1);
        tile.setSocket(slot, toSocket);

        ItemStack carriedStack = player.containerMenu.getCarried();
        carriedStack.shrink(1);

        player.containerMenu.setCarried(carriedStack);

        PacketSocketUpdate packet = new PacketSocketUpdate(tile);
        NetworkUtil.sendToPlayer(packet, player);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleSolderingIronClick(int slot) {
        NetworkUtil.sendToServer(new PacketSolderingIronClick(slot));
    }

    @Override
    public void handleSolderingIronClickServer(
            int slot,
            ServerPlayer player,
            ItemStack itemStack
    ) {
        ItemStack socket = tile.getSocket(slot);

        if (socket.isEmpty()
                || !(itemStack.getItem() instanceof ISolderingIron)) {
            return;
        }

        // Stop if the socketed item cannot fit in the player's inventory.
        if (!InventoryUtil.stowInInventory(
                socket,
                player.getInventory(),
                false
        )) {
            return;
        }

        tile.setSocket(slot, ItemStack.EMPTY);

        InventoryUtil.stowInInventory(
                socket,
                player.getInventory(),
                true
        );

        itemStack.hurtAndBreak(
                1,
                player,
                entity -> entity.broadcastBreakEvent(player.getUsedItemHand())
        );

        PacketSocketUpdate packet = new PacketSocketUpdate(tile);
        NetworkUtil.sendToPlayer(packet, player);
    }
}

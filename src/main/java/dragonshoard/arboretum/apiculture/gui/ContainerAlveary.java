
package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.apiculture.multiblock.TileAlveary;
import dragonshoard.arboretum.core.climate.ClimateRoot;
import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ContainerAlveary extends ContainerTile<TileAlveary> {

    public ContainerAlveary(
            int containerId,
            Inventory playerInventory,
            TileAlveary tile
    ) {
        this(MenuRegistry.ALVEARY.get(), containerId, playerInventory, tile);
    }

    public ContainerAlveary(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        this(containerId, playerInventory, getAlveary(playerInventory, data));
    }

    public ContainerAlveary(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileAlveary tile
    ) {
        super(menuType, containerId, tile, playerInventory, 8, 108);

        ContainerBeeHelper.addSlots(this, tile, false);

        tile.getBeekeepingLogic().clearCachedValues();

        if (tile.getLevel() != null && playerInventory.player instanceof ServerPlayer serverPlayer) {
            IClimateListener listener = ClimateRoot.getInstance()
                    .getListener(tile.getLevel(), tile.getBlockPos());

            if (listener != null) {
                listener.syncToClient(serverPlayer);
            }
        }
    }

    public TileAlveary getTile() {
        return tile;
    }

    private static TileAlveary getAlveary(
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        BlockPos pos = data.readBlockPos();

        if (playerInventory.player.level().getBlockEntity(pos) instanceof TileAlveary tile) {
            return tile;
        }

        throw new IllegalStateException("No Alveary block entity found at " + pos);
    }

    private int beeProgress = -1;

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        beeProgress = updateGuiIfChanged(
                tile,
                tile.getBeekeepingLogic().getBeeProgressPercent(),
                beeProgress
        );
    }
}


package dragonshoard.forestry.apiculture.gui;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import dragonshoard.forestry.api.climate.IClimateListener;
import dragonshoard.forestry.apiculture.tiles.TileBeeHousingBase;
import dragonshoard.forestry.core.climate.ClimateRoot;
import dragonshoard.forestry.core.gui.ContainerAnalyzerProvider;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.packets.PacketGuiUpdate;

public class ContainerBeeHousing
        extends ContainerAnalyzerProvider<TileBeeHousingBase>
        implements IContainerBeeHousing {

    public ContainerBeeHousing(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            TileBeeHousingBase tile,
            boolean hasFrames
    ) {
        super(menuType, containerId, tile, playerInventory, 8, 108);

        ContainerBeeHelper.addSlots(this, tile, hasFrames);

        tile.getBeekeepingLogic().clearCachedValues();

        if (tile.getLevel() != null
                && playerInventory.player instanceof ServerPlayer serverPlayer) {
            IClimateListener listener = ClimateRoot.getInstance()
                    .getListener(tile.getLevel(), tile.getBlockPos());

            if (listener != null) {
                listener.syncToClient(serverPlayer);
            }
        }
    }

    public ContainerBeeHousing(
            MenuType<?> menuType,
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf data,
            boolean hasFrames
    ) {
        this(menuType, containerId, playerInventory, getBeeHousing(playerInventory, data), hasFrames);
    }

    public TileBeeHousingBase getTile() {
        return tile;
    }

    private static TileBeeHousingBase getBeeHousing(
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        BlockPos pos = data.readBlockPos();

        if (playerInventory.player.level().getBlockEntity(pos) instanceof TileBeeHousingBase tile) {
            return tile;
        }

        throw new IllegalStateException("No bee housing block entity found at " + pos);
    }

    private int beeProgress = -1;

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        int currentBeeProgress =
                tile.getBeekeepingLogic().getBeeProgressPercent();

        if (beeProgress != currentBeeProgress) {
            beeProgress = currentBeeProgress;

            IForestryPacketClient packet = new PacketGuiUpdate(tile);
            sendPacketToListeners(packet);
        }
    }
}

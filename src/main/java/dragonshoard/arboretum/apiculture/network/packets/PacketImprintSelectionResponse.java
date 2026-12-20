
package dragonshoard.arboretum.apiculture.network.packets;

import dragonshoard.arboretum.apiculture.gui.ContainerImprinter;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketImprintSelectionResponse extends ForestryPacket implements IForestryPacketClient {

    private final int primary;
    private final int secondary;

    public PacketImprintSelectionResponse(int primaryIndex, int secondaryIndex) {
        this.primary = primaryIndex;
        this.secondary = secondaryIndex;
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.IMPRINT_SELECTION_RESPONSE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeVarInt(primary);
        data.writeVarInt(secondary);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            AbstractContainerMenu container = player.containerMenu;

            if (container instanceof ContainerImprinter imprinter) {
                int primaryIndex = data.readVarInt();
                int secondaryIndex = data.readVarInt();

                imprinter.setSelection(primaryIndex, secondaryIndex);
            }
        }
    }
}

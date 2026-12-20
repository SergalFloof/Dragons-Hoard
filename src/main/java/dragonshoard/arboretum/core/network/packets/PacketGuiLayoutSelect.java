
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.core.circuits.ContainerSolderingIron;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketGuiLayoutSelect extends ForestryPacket implements IForestryPacketClient {

    private final String layoutUid;

    public PacketGuiLayoutSelect(String layoutUid) {
        this.layoutUid = layoutUid;
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.GUI_LAYOUT_SELECT;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeUtf(layoutUid);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
            String layoutUid = data.readUtf(1024);
            AbstractContainerMenu menu = player.containerMenu;

            if (!(menu instanceof ContainerSolderingIron solderingIron)) {
                return;
            }

            ICircuitLayout layout = ChipsetManager.circuitRegistry.getLayout(layoutUid);

            if (layout != null) {
                solderingIron.setLayout(layout);
            }
        }
    }
}

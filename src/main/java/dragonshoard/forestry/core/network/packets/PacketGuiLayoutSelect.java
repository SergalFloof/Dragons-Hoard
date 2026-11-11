
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.core.circuits.ContainerSolderingIron;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;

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

    @SideOnly(Side.CLIENT)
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

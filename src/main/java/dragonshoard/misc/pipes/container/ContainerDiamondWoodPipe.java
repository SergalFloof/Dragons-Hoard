
package dragonshoard.misc.pipes.container;

import java.io.IOException;

import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;
import dragonshoard.core.gui.ContainerPipe;
import dragonshoard.core.gui.slot.SlotPhantom;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourWoodDiamond;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourWoodDiamond.FilterMode;

import net.minecraft.world.entity.player.Player;

import net.minecraftforge.network.NetworkEvent;

public class ContainerDiamondWoodPipe extends ContainerPipe {

    private final PipeBehaviourWoodDiamond behaviour;

    public ContainerDiamondWoodPipe(
            Player player,
            PipeBehaviourWoodDiamond behaviour
    ) {
        super(player, behaviour.pipe.getHolder());

        this.behaviour = behaviour;

        behaviour.pipe.getHolder().onPlayerOpen(player);

        addFullPlayerInventory(79);

        for (int i = 0; i < 9; i++) {
            addSlot(new SlotPhantom(
                    behaviour.filters,
                    i,
                    8 + i * 18,
                    18
            ));
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        behaviour.pipe.getHolder().onPlayerClose(player);
    }

    public void sendNewFilterMode(FilterMode newFilterMode) {
        sendMessage(NET_DATA, buffer ->
                buffer.writeEnumValue(newFilterMode)
        );
    }

    @Override
    public void readMessage(
            int id,
            PacketBufferBC buffer,
            NetworkEvent.Context context
    ) throws IOException {
        super.readMessage(id, buffer, context);

        if (id == NET_DATA
                && context.getDirection().getReceptionSide().isServer()) {
            behaviour.filterMode = buffer.readEnumValue(FilterMode.class);

            behaviour.pipe.getHolder().scheduleNetworkUpdate(
                    PipeMessageReceiver.BEHAVIOUR
            );
        }
    }
}

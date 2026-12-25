
package dragonshoard.misc.pipes.container;

import java.io.IOException;
import java.util.EnumMap;

import dragonshoard.api.pipes.core.IPipeHolder.PipeMessageReceiver;
import dragonshoard.core.gui.ContainerPipe;
import dragonshoard.core.gui.Widget_Neptune;
import dragonshoard.core.gui.slot.SlotPhantom;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourEmzuli;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourEmzuli.SlotIndex;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;

import net.minecraftforge.network.NetworkEvent;

public class ContainerEmzuliPipe_BC8 extends ContainerPipe {

    public final PipeBehaviourEmzuli behaviour;

    public final EnumMap<SlotIndex, PaintWidget> paintWidgets =
            new EnumMap<>(SlotIndex.class);

    public ContainerEmzuliPipe_BC8(
            Player player,
            PipeBehaviourEmzuli behaviour
    ) {
        super(player, behaviour.pipe.getHolder());

        this.behaviour = behaviour;

        behaviour.pipe.getHolder().onPlayerOpen(player);

        addFullPlayerInventory(84);

        addSlot(new SlotPhantom(behaviour.invFilters, 0, 25, 21));
        addSlot(new SlotPhantom(behaviour.invFilters, 1, 25, 49));
        addSlot(new SlotPhantom(behaviour.invFilters, 2, 134, 21));
        addSlot(new SlotPhantom(behaviour.invFilters, 3, 134, 49));

        for (SlotIndex index : SlotIndex.VALUES) {
            createPaintWidget(index);
        }
    }

    private void createPaintWidget(SlotIndex index) {
        PaintWidget widget = new PaintWidget(this, index);
        addWidget(widget);
        paintWidgets.put(index, widget);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        behaviour.pipe.getHolder().onPlayerClose(player);
    }

    public static class PaintWidget
            extends Widget_Neptune<ContainerEmzuliPipe_BC8> {

        public final SlotIndex index;

        public PaintWidget(
                ContainerEmzuliPipe_BC8 container,
                SlotIndex index
        ) {
            super(container);
            this.index = index;
        }

        public void setColour(DyeColor colour) {
            sendWidgetData(buffer -> {
                buffer.writeBoolean(colour != null);

                if (colour != null) {
                    buffer.writeEnum(colour);
                }
            });
        }

        @Override
        public void handleWidgetDataServer(
                NetworkEvent.Context context,
                PacketBufferBC buffer
        ) throws IOException {
            DyeColor colour = buffer.readBoolean()
                    ? buffer.readEnum(DyeColor.class)
                    : null;

            container.behaviour.setSlotColour(index, colour);

            container.behaviour.pipe.getHolder()
                    .scheduleNetworkGuiUpdate(PipeMessageReceiver.BEHAVIOUR);
        }
    }
}

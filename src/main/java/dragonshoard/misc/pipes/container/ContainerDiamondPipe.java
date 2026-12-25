
package dragonshoard.misc.pipes.container;

import dragonshoard.core.gui.ContainerPipe;
import dragonshoard.core.gui.slot.SlotPhantom;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourDiamond;

import net.minecraft.world.entity.player.Player;

public class ContainerDiamondPipe extends ContainerPipe {

    private final PipeBehaviourDiamond behaviour;

    public ContainerDiamondPipe(
            Player player,
            PipeBehaviourDiamond behaviour
    ) {
        super(player, behaviour.pipe.getHolder());

        this.behaviour = behaviour;

        behaviour.pipe.getHolder().onPlayerOpen(player);

        for (int y = 0; y < 6; y++) {
            for (int x = 0; x < 9; x++) {
                addSlot(new SlotPhantom(
                        behaviour.filters,
                        x + y * 9,
                        8 + x * 18,
                        18 + y * 18
                ));
            }
        }

        addFullPlayerInventory(140);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        behaviour.pipe.getHolder().onPlayerClose(player);
    }
}

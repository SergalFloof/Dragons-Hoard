
package dragonshoard.core.gui;

import dragonshoard.api.pipes.core.IPipeHolder;

import net.minecraft.world.entity.player.Player;

public abstract class ContainerPipe extends ContainerBC_Neptune {

    public final IPipeHolder pipeHolder;

    protected ContainerPipe(Player player, IPipeHolder pipeHolder) {
        super(player);
        this.pipeHolder = pipeHolder;
    }

    protected ContainerPipe(
            Player player,
            int containerId,
            IPipeHolder pipeHolder
    ) {
        super(player, containerId);
        this.pipeHolder = pipeHolder;
    }

    @Override
    public final boolean stillValid(Player player) {
        return pipeHolder.canPlayerInteract(player);
    }
}

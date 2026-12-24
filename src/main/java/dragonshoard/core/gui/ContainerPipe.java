package buildcraft.lib.gui;

import dragonshoard.api.transport.pipe.IPipeHolder;
import net.minecraft.entity.player.EntityPlayer;

public abstract class ContainerPipe
  extends ContainerBC_Neptune
{
  public final IPipeHolder pipeHolder;

  public ContainerPipe(EntityPlayer player, IPipeHolder pipeHolder) {
    super(player);
    this.pipeHolder = pipeHolder;
  }

  public final boolean func_75145_c(EntityPlayer player) {
    return this.pipeHolder.canPlayerInteract(player);
  }
}

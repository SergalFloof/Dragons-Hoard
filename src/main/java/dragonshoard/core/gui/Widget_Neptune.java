package buildcraft.lib.gui;

import buildcraft.lib.net.IPayloadReceiver;
import buildcraft.lib.net.IPayloadWriter;
import buildcraft.lib.net.PacketBufferBC;
import java.io.IOException;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public abstract class Widget_Neptune<C extends ContainerBC_Neptune>
  implements IPayloadReceiver
{
  public final C container;

  public Widget_Neptune(C container) {
    this.container = container;
  }

  public boolean isRemote() {
    return ((ContainerBC_Neptune)this.container).player.field_70170_p.field_72995_K;
  }

  protected final void sendWidgetData(IPayloadWriter writer) {
    this.container.sendWidgetData(this, writer);
  }

  public IMessage handleWidgetDataServer(MessageContext ctx, PacketBufferBC buffer) throws IOException {
    return null;
  }

  @SideOnly(Side.CLIENT)
  public IMessage handleWidgetDataClient(MessageContext ctx, PacketBufferBC buffer) throws IOException {
    return null;
  }

  public IMessage receivePayload(MessageContext ctx, PacketBufferBC buffer) throws IOException {
    if (ctx.side == Side.CLIENT) {
      return handleWidgetDataClient(ctx, buffer);
    }
    return handleWidgetDataServer(ctx, buffer);
  }
}

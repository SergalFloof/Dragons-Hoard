package buildcraft.lib.gui;

import buildcraft.lib.tile.TileBC_Neptune;
import net.minecraft.entity.player.EntityPlayer;

public abstract class ContainerBCTile<T extends TileBC_Neptune>
  extends ContainerBC_Neptune
{
  public final T tile;

  public ContainerBCTile(EntityPlayer player, T tile) {
    super(player);
    this.tile = tile;
    if (!(tile.func_145831_w()).field_72995_K) {
      tile.onPlayerOpen(player);
    }
  }

  public void func_75134_a(EntityPlayer player) {
    super.func_75134_a(player);
    this.tile.onPlayerClose(player);
  }

  public final boolean func_75145_c(EntityPlayer player) {
    return this.tile.canInteractWith(player);
  }

  public void func_75142_b() {
    super.func_75142_b();
    this.tile.sendNetworkGuiTick(this.player);
  }
}

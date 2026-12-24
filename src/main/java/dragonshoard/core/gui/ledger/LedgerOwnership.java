package buildcraft.lib.gui.ledger;

import dragonshoard.api.core.render.ISprite;
import buildcraft.lib.gui.BuildCraftGui;
import buildcraft.lib.gui.GuiIcon;
import buildcraft.lib.gui.config.GuiConfigManager;
import buildcraft.lib.misc.SpriteUtil;
import buildcraft.lib.tile.TileBC_Neptune;
import com.mojang.authlib.GameProfile;
import net.minecraft.util.ResourceLocation;

public class LedgerOwnership
  extends Ledger_Neptune
{
  private final TileBC_Neptune tile;

  public LedgerOwnership(BuildCraftGui gui, TileBC_Neptune tile, boolean expandPositive) {
    super(gui, -2035457, expandPositive);
    this.title = "gui.ledger.ownership";
    this.tile = tile;

    appendText(this::getOwnerName, 0);

    calculateMaxSize();
    setOpenProperty(GuiConfigManager.getOrAddBoolean(new ResourceLocation("buildcraftlib:base"), "ledger.owner.is_open", false));
  }

  protected void drawIcon(double x, double y) {
    ISprite sprite = SpriteUtil.getFaceSprite(this.tile.getOwner());
    GuiIcon.draw(sprite, x, y, x + 16.0D, y + 16.0D);
    sprite = SpriteUtil.getFaceOverlaySprite(this.tile.getOwner());
    if (sprite != null) {
      GuiIcon.draw(sprite, x - 0.5D, y - 0.5D, x + 17.0D, y + 17.0D);
    }
  }

  private String getOwnerName() {
    GameProfile owner = this.tile.getOwner();
    if (owner == null) {
      return "no-one";
    }
    return owner.getName();
  }
}

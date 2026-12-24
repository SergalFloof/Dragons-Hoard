package buildcraft.lib.gui.ledger;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.api.enums.EnumPowerStage;
import buildcraft.lib.BCLibSprites;
import buildcraft.lib.engine.IEngineLikeForLedger;
import buildcraft.lib.gui.BuildCraftGui;
import buildcraft.lib.gui.GuiIcon;
import buildcraft.lib.gui.config.GuiConfigManager;
import buildcraft.lib.misc.LocaleUtil;
import net.minecraft.util.ResourceLocation;

public class LedgerEngine
  extends Ledger_Neptune
{
  private static final int OVERLAY_COLOUR = -2855905;
  private static final int HEADER_COLOUR = -1980113;
  private static final int SUB_HEADER_COLOUR = -5591112;
  private static final int TEXT_COLOUR = -16777216;
  public final IEngineLikeForLedger engine;

  public LedgerEngine(BuildCraftGui gui, IEngineLikeForLedger engine, boolean expandPositive) {
    super(gui, -2855905, expandPositive);
    this.engine = engine;
    this.title = "gui.power";

    appendText(LocaleUtil.localize("gui.currentOutput") + ":", -5591112).setDropShadow(true);
    appendText(() -> LocaleUtil.localizeMjFlow(engine.getCurrentMjOutput()), -16777216);
    appendText(LocaleUtil.localize("gui.stored") + ":", -5591112).setDropShadow(true);
    appendText(() -> LocaleUtil.localizeMj(engine.getMjStored()), -16777216);
    appendText(LocaleUtil.localize("gui.heat") + ":", -5591112).setDropShadow(true);
    appendText(() -> LocaleUtil.localizeHeat(engine.getHeat()), -16777216);
    calculateMaxSize();

    setOpenProperty(GuiConfigManager.getOrAddBoolean(new ResourceLocation("buildcraftlib:engine"), "ledger.power.is_open", false));
  }

  public int getTitleColour() {
    return -1980113;
  }

  protected void drawIcon(double x, double y) {
    ISprite sprite;
    switch (this.engine.getPowerStage()) {
      case OVERHEAT:
        sprite = BCLibSprites.ENGINE_OVERHEAT;
        break;
      case RED:
      case YELLOW:
        sprite = BCLibSprites.ENGINE_WARM;
        break;
      default:
        sprite = this.engine.isEngineOn() ? BCLibSprites.ENGINE_ACTIVE : BCLibSprites.ENGINE_INACTIVE; break;
    }
    GuiIcon.draw(sprite, x, y, x + 16.0D, y + 16.0D);
  }
}

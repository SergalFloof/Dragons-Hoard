package buildcraft.lib.gui;

import buildcraft.lib.gui.json.BuildCraftJsonGui;
import buildcraft.lib.gui.ledger.LedgerHelp;
import buildcraft.lib.gui.pos.IGuiArea;
import java.io.IOException;
import java.util.function.Function;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;

public class GuiScreenBuildCraft
  extends GuiScreen
{
  public final BuildCraftGui mainGui;

  public GuiScreenBuildCraft() {
    this(g -> new BuildCraftGui(g));
  }

  public GuiScreenBuildCraft(IGuiArea area) {
    this(g -> new BuildCraftGui(g, area));
  }

  public GuiScreenBuildCraft(Function<GuiScreenBuildCraft, BuildCraftGui> constructor) {
    this.mainGui = constructor.apply(this);
    standardLedgerInit();
  }

  public GuiScreenBuildCraft(ResourceLocation jsonGuiDef) {
    BuildCraftJsonGui jsonGui = new BuildCraftJsonGui(this, jsonGuiDef);
    this.mainGui = (BuildCraftGui)jsonGui;
    standardLedgerInit();
  }

  public GuiScreenBuildCraft(ResourceLocation jsonGuiDef, IGuiArea area) {
    BuildCraftJsonGui jsonGui = new BuildCraftJsonGui(this, area, jsonGuiDef);
    this.mainGui = (BuildCraftGui)jsonGui;
    standardLedgerInit();
  }

  private final void standardLedgerInit() {
    if (shouldAddHelpLedger()) {
      this.mainGui.shownElements.add(new LedgerHelp(this.mainGui, false));
    }
  }

  protected boolean shouldAddHelpLedger() {
    return true;
  }

  public void func_73876_c() {
    super.func_73876_c();
    this.mainGui.tick();
  }

  public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
    this.mainGui.drawBackgroundLayer(partialTicks, mouseX, mouseY, this::drawMenuBackground);
    this.mainGui.drawElementBackgrounds();
    this.mainGui.drawElementForegrounds(this::drawMenuBackground);
  }

  private void drawMenuBackground() {
    func_146278_c(0);
  }

  protected void func_73864_a(int mouseX, int mouseY, int mouseButton) throws IOException {
    if (!this.mainGui.onMouseClicked(mouseX, mouseY, mouseButton)) {
      super.func_73864_a(mouseX, mouseY, mouseButton);
    }
  }

  protected void func_146286_b(int mouseX, int mouseY, int state) {
    super.func_146286_b(mouseX, mouseY, state);
    this.mainGui.onMouseReleased(mouseX, mouseY, state);
  }

  protected void func_146273_a(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
    super.func_146273_a(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    this.mainGui.onMouseDragged(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
  }

  protected void func_73869_a(char typedChar, int keyCode) throws IOException {
    if (!this.mainGui.onKeyTyped(typedChar, keyCode))
      super.func_73869_a(typedChar, keyCode);
  }
}

/*    */ package buildcraft.lib.gui.widget;
/*    */ 
/*    */ import buildcraft.lib.fluid.Tank;
/*    */ import buildcraft.lib.gui.BuildCraftGui;
/*    */ import buildcraft.lib.gui.ContainerBC_Neptune;
/*    */ import buildcraft.lib.gui.GuiElementSimple;
/*    */ import buildcraft.lib.gui.GuiIcon;
/*    */ import buildcraft.lib.gui.IGuiElement;
/*    */ import buildcraft.lib.gui.IInteractionElement;
/*    */ import buildcraft.lib.gui.Widget_Neptune;
/*    */ import buildcraft.lib.gui.elem.ToolTip;
/*    */ import buildcraft.lib.gui.help.ElementHelpInfo;
/*    */ import buildcraft.lib.gui.pos.IGuiArea;
/*    */ import buildcraft.lib.gui.pos.IGuiPosition;
/*    */ import buildcraft.lib.misc.GuiUtil;
/*    */ import buildcraft.lib.net.IPayloadWriter;
/*    */ import buildcraft.lib.net.PacketBufferBC;
/*    */ import java.io.IOException;
/*    */ import java.util.List;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
/*    */ import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
/*    */ import net.minecraftforge.fml.relauncher.Side;
/*    */ import net.minecraftforge.fml.relauncher.SideOnly;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class WidgetFluidTank
/*    */   extends Widget_Neptune<ContainerBC_Neptune>
/*    */ {
/*    */   private static final byte NET_CLICK = 0;
/*    */   private final Tank tank;
/*    */   
/*    */   public WidgetFluidTank(ContainerBC_Neptune container, Tank tank) {
/* 37 */     super(container);
/* 38 */     this.tank = tank;
/*    */   }
/*    */ 
/*    */   
/*    */   public IMessage handleWidgetDataServer(MessageContext ctx, PacketBufferBC buffer) throws IOException {
/* 43 */     byte id = buffer.readByte();
/* 44 */     if (id == 0) {
/* 45 */       this.tank.onGuiClicked(this.container);
/*    */     }
/* 47 */     return null;
/*    */   }
/*    */   
/*    */   @SideOnly(Side.CLIENT)
/*    */   public IGuiElement createGuiElement(BuildCraftGui gui, IGuiArea area, GuiIcon overlay) {
/* 52 */     return (IGuiElement)new GuiElementFluidTank(gui, area, overlay);
/*    */   }
/*    */   
/*    */   private final class GuiElementFluidTank extends GuiElementSimple implements IInteractionElement {
/*    */     private final GuiIcon overlay;
/*    */     
/*    */     public GuiElementFluidTank(BuildCraftGui gui, IGuiArea area, GuiIcon overlay) {
/* 59 */       super(gui, area);
/* 60 */       this.overlay = overlay;
/*    */     }
/*    */ 
/*    */     
/*    */     public void drawBackground(float partialTicks) {
/* 65 */       GuiUtil.drawFluid((IGuiArea)this, WidgetFluidTank.this.tank);
/* 66 */       if (this.overlay != null) {
/* 67 */         this.overlay.drawCutInside((IGuiArea)this);
/*    */       }
/*    */     }
/*    */ 
/*    */     
/*    */     public void onMouseClicked(int button) {
/* 73 */       if (contains((IGuiPosition)this.gui.mouse)) {
/* 74 */         WidgetFluidTank.this.sendWidgetData(buffer -> buffer.writeByte(0));
/*    */       }
/*    */     }
/*    */ 
/*    */     
/*    */     public void addToolTips(List<ToolTip> tooltips) {
/* 80 */       if (contains((IGuiPosition)this.gui.mouse)) {
/* 81 */         ToolTip tooltip = WidgetFluidTank.this.tank.getToolTip();
/* 82 */         tooltip.refresh();
/* 83 */         tooltips.add(tooltip);
/*    */       } 
/*    */     }
/*    */ 
/*    */     
/*    */     public void addHelpElements(List<ElementHelpInfo.HelpPosition> elements) {
/* 89 */       elements.add(WidgetFluidTank.this.tank.helpInfo.target(expand(4.0D)));
/*    */     }
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\lib\gui\widget\WidgetFluidTank.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
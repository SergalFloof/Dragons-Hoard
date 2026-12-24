/*     */ package buildcraft.lib.gui.statement;
/*     */ 
/*     */ import buildcraft.api.statements.IGuiSlot;
/*     */ import buildcraft.lib.client.sprite.SpriteNineSliced;
/*     */ import buildcraft.lib.gui.BuildCraftGui;
/*     */ import buildcraft.lib.gui.GuiElementSimple;
/*     */ import buildcraft.lib.gui.IMenuElement;
/*     */ import buildcraft.lib.gui.elem.ToolTip;
/*     */ import buildcraft.lib.gui.pos.GuiRectangle;
/*     */ import buildcraft.lib.gui.pos.IGuiArea;
/*     */ import buildcraft.lib.gui.pos.IGuiPosition;
/*     */ import buildcraft.lib.misc.data.IReference;
/*     */ import java.util.Arrays;
/*     */ import java.util.List;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ 
/*     */ public class GuiElementStatementVariant
/*     */   extends GuiElementSimple
/*     */   implements IMenuElement {
/*  20 */   public static final SpriteNineSliced SELECTION_HOVER = GuiElementStatement.SELECTION_HOVER;
/*     */ 
/*     */   
/*  23 */   private static final int[][] OFFSET_HOVER = new int[][] { { 0, 0 }, { -1, -1 }, { 0, -1 }, { 1, -1 }, { 1, 0 }, { 1, 1 }, { 0, 1 }, { -1, 1 }, { -1, 0 }, { -2, -2 }, { -1, -2 }, { 0, -2 }, { 1, -2 }, { 2, -2 }, { 2, -1 }, { 2, 0 }, { 2, 1 }, { 2, 2 }, { 1, 2 }, { 0, 2 }, { -1, 2 }, { -2, 2 }, { -2, 1 }, { -2, 0 }, { -2, -1 } };
/*     */ 
/*     */ 
/*     */   
/*     */   private final IReference<? extends IGuiSlot> ref;
/*     */ 
/*     */ 
/*     */   
/*     */   private final IGuiSlot[] possible;
/*     */ 
/*     */ 
/*     */   
/*     */   private final IGuiArea[] posPossible;
/*     */ 
/*     */ 
/*     */   
/*     */   public GuiElementStatementVariant(BuildCraftGui gui, IGuiArea element, IReference<? extends IGuiSlot> ref, IGuiSlot[] possible, IGuiArea[] posPossible) {
/*  40 */     super(gui, element);
/*  41 */     this.ref = ref;
/*  42 */     this.possible = possible;
/*  43 */     this.posPossible = posPossible;
/*     */   }
/*     */ 
/*     */   
/*     */   public static GuiElementStatementVariant create(BuildCraftGui gui, IGuiArea parent, IReference<? extends IGuiSlot> ref, IGuiSlot[] possible) {
/*  48 */     int count = Math.min(OFFSET_HOVER.length, possible.length);
/*  49 */     possible = (possible.length == count) ? possible : Arrays.<IGuiSlot>copyOf(possible, count);
/*  50 */     IGuiArea[] posPossible = new IGuiArea[count];
/*  51 */     IGuiArea base = (new GuiRectangle(18.0D, 18.0D)).offset((IGuiPosition)parent);
/*  52 */     for (int i = 0; i < count; i++) {
/*  53 */       posPossible[i] = base.offset((OFFSET_HOVER[i][0] * 18), (OFFSET_HOVER[i][1] * 18));
/*     */     }
/*  55 */     int sub = 18 * ((count > 9) ? 2 : 1);
/*  56 */     int add = 18 * ((count > 9) ? 3 : 1);
/*  57 */     int offset = -sub - 4;
/*  58 */     int size = 8 + add + 36;
/*  59 */     IGuiArea area = (new GuiRectangle(offset, offset, size, size)).offset((IGuiPosition)parent);
/*  60 */     return new GuiElementStatementVariant(gui, area, ref, possible, posPossible);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void iteratePossible(ISlotIter iter) {
/*  68 */     for (int p = 0; p < this.possible.length; p++) {
/*  69 */       IGuiSlot slot = this.possible[p];
/*  70 */       if (slot != null) {
/*  71 */         iter.iterate(this.posPossible[p], slot);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void drawBackground(float partialTicks) {
/*  80 */     GlStateManager.func_179094_E();
/*     */     
/*  82 */     GlStateManager.func_179109_b(0.0F, 0.0F, 1000.0F);
/*  83 */     GlStateManager.func_179124_c(1.0F, 1.0F, 1.0F);
/*  84 */     SELECTION_HOVER.draw((IGuiArea)this);
/*  85 */     iteratePossible((pos, slot) -> {
/*     */           double x = pos.getX();
/*     */           double y = pos.getY();
/*     */           GuiElementStatementSource.drawGuiSlot(slot, x, y);
/*     */         });
/*  90 */     GlStateManager.func_179121_F();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void drawForeground(float partialTicks) {}
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void addToolTips(List<ToolTip> tooltips) {
/* 102 */     iteratePossible((pos, slot) -> {
/*     */           if (pos.contains((IGuiPosition)this.gui.mouse)) {
/*     */             tooltips.add(new ToolTip(slot.getTooltip()));
/*     */           }
/*     */         });
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void onMouseReleased(int button) {
/* 113 */     this.gui.currentMenu = null;
/* 114 */     iteratePossible((pos, slot) -> {
/*     */           if (pos.contains((IGuiPosition)this.gui.mouse))
/*     */             this.ref.setIfCan(slot); 
/*     */         });
/*     */   }
/*     */   
/*     */   static interface ISlotIter {
/*     */     void iterate(IGuiArea param1IGuiArea, IGuiSlot param1IGuiSlot);
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\lib\gui\statement\GuiElementStatementVariant.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
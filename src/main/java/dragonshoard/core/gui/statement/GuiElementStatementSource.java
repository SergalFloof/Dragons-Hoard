/*     */ package buildcraft.lib.gui.statement;
/*     */ 
/*     */ import buildcraft.api.core.EnumPipePart;
/*     */ import buildcraft.api.core.render.ISprite;
/*     */ import buildcraft.api.statements.IGuiSlot;
/*     */ import buildcraft.api.statements.IStatementParameter;
/*     */ import buildcraft.lib.gui.BuildCraftGui;
/*     */ import buildcraft.lib.gui.GuiIcon;
/*     */ import buildcraft.lib.gui.IGuiElement;
/*     */ import buildcraft.lib.gui.IInteractionElement;
/*     */ import buildcraft.lib.gui.elem.ToolTip;
/*     */ import buildcraft.lib.gui.pos.GuiRectangle;
/*     */ import buildcraft.lib.gui.pos.IGuiPosition;
/*     */ import buildcraft.lib.statement.StatementContext;
/*     */ import buildcraft.lib.statement.StatementWrapper;
/*     */ import java.util.List;
/*     */ import javax.annotation.Nullable;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GuiElementStatementSource<S extends IGuiSlot>
/*     */   implements IInteractionElement
/*     */ {
/*     */   public final BuildCraftGui gui;
/*     */   public final IGuiPosition position;
/*     */   public final StatementContext<S> ctx;
/*     */   private final boolean left;
/*     */   public final GuiElementStatementDrag dragger;
/*     */   
/*     */   public GuiElementStatementSource(BuildCraftGui gui, boolean left, StatementContext<S> ctx) {
/*  32 */     this.gui = gui;
/*  33 */     this.left = left;
/*  34 */     this.ctx = ctx;
/*  35 */     if (left) {
/*  36 */       this.position = gui.lowerLeftLedgerPos.offset(() -> -getWidth(), 0.0D);
/*  37 */       gui.lowerLeftLedgerPos = getPosition(1, 1);
/*     */     } else {
/*  39 */       this.position = gui.lowerRightLedgerPos;
/*  40 */       gui.lowerRightLedgerPos = getPosition(-1, 1);
/*     */     } 
/*  42 */     GuiElementStatementDrag drag = null;
/*  43 */     for (IGuiElement element : gui.shownElements) {
/*  44 */       if (element instanceof GuiElementStatementDrag) {
/*  45 */         drag = (GuiElementStatementDrag)element;
/*     */         break;
/*     */       } 
/*     */     } 
/*  49 */     if (drag == null) {
/*  50 */       drag = new GuiElementStatementDrag(gui);
/*  51 */       gui.shownElements.add(drag);
/*     */     } 
/*  53 */     this.dragger = drag;
/*     */   }
/*     */ 
/*     */   
/*     */   public double getX() {
/*  58 */     return this.position.getX();
/*     */   }
/*     */ 
/*     */   
/*     */   public double getY() {
/*  63 */     return this.position.getY();
/*     */   }
/*     */ 
/*     */   
/*     */   public double getWidth() {
/*  68 */     int width = 0;
/*  69 */     for (StatementContext.StatementGroup<S> group : (Iterable<StatementContext.StatementGroup<S>>)this.ctx.getAllPossible()) {
/*  70 */       int count = group.getValues().size();
/*  71 */       width = Math.max(width, count);
/*     */     } 
/*  73 */     return (Math.min(4, width) * 18);
/*     */   }
/*     */ 
/*     */   
/*     */   public double getHeight() {
/*  78 */     int height = 0;
/*  79 */     for (StatementContext.StatementGroup<S> group : (Iterable<StatementContext.StatementGroup<S>>)this.ctx.getAllPossible()) {
/*  80 */       int count = group.getValues().size();
/*  81 */       height += (count + 3) / 4;
/*     */     } 
/*  83 */     return (height * 18 + 4);
/*     */   }
/*     */   
/*     */   private void iterateSlots(ISlotIter<S> iter) {
/*  87 */     int dx = this.left ? -1 : 1;
/*  88 */     int sx = this.left ? 3 : 0;
/*  89 */     int ex = sx + dx * 4;
/*  90 */     int x = sx;
/*  91 */     int y = 0;
/*  92 */     for (StatementContext.StatementGroup<S> group : (Iterable<StatementContext.StatementGroup<S>>)this.ctx.getAllPossible()) {
/*  93 */       int visited = 0;
/*  94 */       for (IGuiSlot iGuiSlot : group.getValues()) {
/*  95 */         double px = getX() + (x * 18);
/*  96 */         double py = getY() + (y * 18);
/*  97 */         iter.iterate((S)iGuiSlot, new GuiRectangle(px, py, 18.0D, 18.0D));
/*  98 */         visited++;
/*  99 */         x += dx;
/* 100 */         if (x == ex) {
/* 101 */           x = sx;
/* 102 */           y++;
/*     */         } 
/*     */       } 
/*     */       
/* 106 */       if (visited > 0 && x != sx) {
/* 107 */         x = sx;
/* 108 */         y++;
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void drawBackground(float partialTicks) {
/* 119 */     iterateSlots((s, area) -> drawAt((S)s, area.x, area.y));
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void drawAt(@Nullable S slot, double x, double y) {
/* 126 */     drawGuiSlot((IGuiSlot)slot, x, y);
/*     */   }
/*     */   
/*     */   public static void drawGuiSlot(@Nullable IGuiSlot guiSlot, double x, double y) {
/* 130 */     if (guiSlot instanceof IStatementParameter) {
/* 131 */       ParameterRenderer.draw((IStatementParameter)guiSlot, x, y);
/*     */       return;
/*     */     } 
/* 134 */     GuiIcon background = GuiElementStatement.SLOT_COLOUR;
/* 135 */     if (guiSlot instanceof StatementWrapper) {
/* 136 */       EnumPipePart part = ((StatementWrapper)guiSlot).sourcePart;
/* 137 */       if (part != EnumPipePart.CENTER) {
/* 138 */         background = background.offset(0.0D, ((1 + part.getIndex()) * 18));
/*     */       }
/*     */     } 
/* 141 */     background.drawAt(x, y);
/* 142 */     if (guiSlot != null) {
/* 143 */       ISprite sprite = guiSlot.getSprite();
/* 144 */       if (sprite != null) {
/* 145 */         GuiIcon.drawAt(sprite, x + 1.0D, y + 1.0D, 16.0D);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void addToolTips(List<ToolTip> tooltips) {
/* 152 */     iterateSlots((slot, area) -> {
/*     */           if (slot == null) {
/*     */             return;
/*     */           }
/*     */           if (area.contains((IGuiPosition)this.gui.mouse))
/*     */             tooltips.add(new ToolTip(slot.getTooltip())); 
/*     */         });
/*     */   }
/*     */   
/*     */   public void onMouseClicked(int button) {
/* 162 */     if (button == 0)
/* 163 */       iterateSlots((slot, area) -> {
/*     */             if (area.contains((IGuiPosition)this.gui.mouse))
/*     */               this.dragger.startDragging(slot); 
/*     */           }); 
/*     */   }
/*     */   
/*     */   static interface ISlotIter<S extends IGuiSlot> {
/*     */     void iterate(@Nullable S param1S, GuiRectangle param1GuiRectangle);
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\lib\gui\statement\GuiElementStatementSource.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
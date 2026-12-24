/*     */ package buildcraft.lib.gui.statement;
/*     */ 
/*     */ import buildcraft.api.core.render.ISprite;
/*     */ import buildcraft.api.statements.IGuiSlot;
/*     */ import buildcraft.api.statements.IStatement;
/*     */ import buildcraft.lib.BCLibSprites;
/*     */ import buildcraft.lib.client.sprite.SpriteNineSliced;
/*     */ import buildcraft.lib.client.sprite.SpriteRaw;
/*     */ import buildcraft.lib.gui.BuildCraftGui;
/*     */ import buildcraft.lib.gui.GuiElementSimple;
/*     */ import buildcraft.lib.gui.GuiIcon;
/*     */ import buildcraft.lib.gui.IInteractionElement;
/*     */ import buildcraft.lib.gui.elem.ToolTip;
/*     */ import buildcraft.lib.gui.pos.IGuiArea;
/*     */ import buildcraft.lib.gui.pos.IGuiPosition;
/*     */ import buildcraft.lib.misc.data.IReference;
/*     */ import buildcraft.lib.statement.FullStatement;
/*     */ import buildcraft.lib.statement.StatementContext;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Collections;
/*     */ import java.util.List;
/*     */ import net.minecraft.client.gui.GuiScreen;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GuiElementStatement<S extends IStatement>
/*     */   extends GuiElementSimple
/*     */   implements IInteractionElement, IReference<S>
/*     */ {
/*  39 */   public static final ResourceLocation TEXTURE_SELECTOR = new ResourceLocation("buildcraftlib:textures/gui/misc_slots.png");
/*  40 */   public static final GuiIcon SLOT_COLOUR = new GuiIcon(TEXTURE_SELECTOR, 0.0D, 0.0D, 18.0D, 18.0D);
/*  41 */   public static final GuiIcon ICON_SLOT_BLOCKED = SLOT_COLOUR.offset(18.0D, 0.0D);
/*  42 */   public static final GuiIcon ICON_SLOT_NOT_SET = ICON_SLOT_BLOCKED.offset(18.0D, 0.0D);
/*  43 */   public static final SpriteRaw ICON_SELECT_HOVER = new SpriteRaw(TEXTURE_SELECTOR, 18.0D, 18.0D, 36.0D, 36.0D, 256.0D);
/*  44 */   public static final SpriteNineSliced SELECTION_HOVER = new SpriteNineSliced((ISprite)ICON_SELECT_HOVER, 8, 8, 28, 28, 36);
/*     */   
/*     */   private final FullStatement<S> ref;
/*     */   
/*     */   private final StatementContext<?> ctx;
/*     */   
/*     */   private final boolean draw;
/*     */   
/*     */   public GuiElementStatement(BuildCraftGui gui, IGuiArea element, FullStatement<S> ref, StatementContext<?> ctx, boolean draw) {
/*  53 */     super(gui, element);
/*  54 */     this.ref = ref;
/*  55 */     this.ctx = ctx;
/*  56 */     this.draw = draw;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public S get() {
/*  63 */     return (S)this.ref.get();
/*     */   }
/*     */ 
/*     */   
/*     */   public void set(S to) {
/*  68 */     this.ref.set((IStatement)to);
/*  69 */     this.ref.postSetFromGui(-1);
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean canSet(S value) {
/*  74 */     return this.ref.canSet((IStatement)value);
/*     */   }
/*     */ 
/*     */   
/*     */   public S convertToType(Object value) {
/*  79 */     return (S)this.ref.convertToType(value);
/*     */   }
/*     */ 
/*     */   
/*     */   public Class<S> getHeldType() {
/*  84 */     return this.ref.getHeldType();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void addToolTips(List<ToolTip> tooltips) {
/*  91 */     if (contains((IGuiPosition)this.gui.mouse)) {
/*  92 */       S s = get();
/*  93 */       if (s != null) {
/*  94 */         tooltips.add(new ToolTip(s.getTooltip()));
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void drawBackground(float partialTicks) {
/* 103 */     if (this.draw) {
/* 104 */       IStatement iStatement = this.ref.get();
/* 105 */       double x = getX();
/* 106 */       double y = getY();
/* 107 */       GuiElementStatementSource.drawGuiSlot((IGuiSlot)iStatement, x, y);
/* 108 */       if (!this.ref.canInteract) {
/* 109 */         GuiIcon.drawAt(BCLibSprites.LOCK, x + 1.0D, y + 1.0D, 16.0D);
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void onMouseClicked(int button) {
/* 118 */     if (!contains((IGuiPosition)this.gui.mouse)) {
/*     */       return;
/*     */     }
/* 121 */     if (this.ref.canInteract && button == 0) {
/* 122 */       if (GuiScreen.func_146272_n()) {
/* 123 */         set((S)null);
/*     */         return;
/*     */       } 
/* 126 */       S s = get();
/* 127 */       if (s == null) {
/*     */         return;
/*     */       }
/* 130 */       List<IStatement> possible = new ArrayList<>();
/* 131 */       Collections.addAll(possible, s.getPossible());
/* 132 */       if (!s.isPossibleOrdered()) {
/* 133 */         List<IStatement> list = new ArrayList<>();
/* 134 */         list.add((IStatement)null);
/* 135 */         for (IStatement p2 : possible) {
/* 136 */           if (p2 != null) {
/* 137 */             list.add(p2);
/*     */           }
/*     */         } 
/* 140 */         possible = list;
/*     */       } 
/* 142 */       if (this.ctx != null) {
/* 143 */         possible.removeIf(f -> {
/*     */               for (StatementContext.StatementGroup<?> group : (Iterable<StatementContext.StatementGroup<?>>)this.ctx.getAllPossible()) {
/*     */                 if (group.getValues().contains(f)) {
/*     */                   return false;
/*     */                 }
/*     */               } 
/*     */               return true;
/*     */             });
/*     */       }
/* 152 */       this.gui.currentMenu = GuiElementStatementVariant.create(this.gui, (IGuiArea)this, (IReference)this, (IGuiSlot[])possible.toArray((Object[])new IStatement[0]));
/*     */     } 
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\lib\gui\statement\GuiElementStatement.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
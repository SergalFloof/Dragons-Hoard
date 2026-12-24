/*     */ package buildcraft.lib.misc;
/*     */ 
/*     */ import dragonshoard.api.core.BCLog;
/*     */ import dragonshoard.api.core.render.ISprite;
/*     */ import buildcraft.lib.client.guide.font.IFontRenderer;
/*     */ import buildcraft.lib.client.render.fluid.FluidRenderer;
/*     */ import buildcraft.lib.client.sprite.SpriteNineSliced;
/*     */ import buildcraft.lib.client.sprite.SubSprite;
/*     */ import buildcraft.lib.fluid.Tank;
/*     */ import buildcraft.lib.gui.elem.ToolTip;
/*     */ import buildcraft.lib.gui.pos.GuiRectangle;
/*     */ import buildcraft.lib.gui.pos.IGuiArea;
/*     */ import buildcraft.lib.gui.pos.IGuiPosition;
/*     */ import java.util.ArrayDeque;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Collections;
/*     */ import java.util.Deque;
/*     */ import java.util.List;
/*     */ import java.util.function.DoubleSupplier;
/*     */ import java.util.function.Supplier;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.gui.FontRenderer;
/*     */ import net.minecraft.client.gui.Gui;
/*     */ import net.minecraft.client.gui.GuiScreen;
/*     */ import net.minecraft.client.gui.ScaledResolution;
/*     */ import net.minecraft.client.renderer.GlStateManager;
/*     */ import net.minecraft.client.renderer.RenderHelper;
/*     */ import net.minecraft.client.renderer.RenderItem;
/*     */ import net.minecraft.client.util.ITooltipFlag;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.math.MathHelper;
/*     */ import net.minecraft.util.text.TextFormatting;
/*     */ import net.minecraftforge.fluids.FluidStack;
/*     */ import net.minecraftforge.fml.client.config.GuiUtils;
/*     */ import org.lwjgl.opengl.GL11;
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
/*     */ public class GuiUtil
/*     */ {
/*     */   public static final IGuiArea AREA_WHOLE_SCREEN;
/*  53 */   private static final Deque<GuiRectangle> scissorRegions = new ArrayDeque<>();
/*     */   
/*     */   static {
/*  56 */     AREA_WHOLE_SCREEN = IGuiArea.create(() -> 0.0D, () -> 0.0D, GuiUtil::getScreenWidth, GuiUtil::getScreenHeight);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static int getScreenWidth() {
/*  62 */     return (Minecraft.func_71410_x()).field_71462_r.field_146294_l;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static int getScreenHeight() {
/*  68 */     return (Minecraft.func_71410_x()).field_71462_r.field_146295_m;
/*     */   }
/*     */   
/*     */   public static IGuiArea moveRectangleToCentre(GuiRectangle area) {
/*  72 */     double w = area.width;
/*  73 */     double h = area.height;
/*     */     
/*  75 */     DoubleSupplier posX = () -> (AREA_WHOLE_SCREEN.getWidth() - w) / 2.0D;
/*  76 */     DoubleSupplier posY = () -> (AREA_WHOLE_SCREEN.getHeight() - h) / 2.0D;
/*     */     
/*  78 */     IGuiPosition position = IGuiPosition.create(posX, posY);
/*  79 */     return IGuiArea.create(position, area.width, area.height);
/*     */   }
/*     */   
/*     */   public static IGuiArea moveAreaToCentre(IGuiArea area) {
/*  83 */     if (area instanceof GuiRectangle || area instanceof buildcraft.lib.expression.api.IConstantNode) {
/*  84 */       return moveRectangleToCentre(area.asImmutable());
/*     */     }
/*     */     
/*  87 */     DoubleSupplier posX = () -> (AREA_WHOLE_SCREEN.getWidth() - area.getWidth()) / 2.0D;
/*  88 */     DoubleSupplier posY = () -> (AREA_WHOLE_SCREEN.getHeight() - area.getHeight()) / 2.0D;
/*     */     
/*  90 */     return IGuiArea.create(posX, posY, area::getWidth, area::getHeight);
/*     */   }
/*     */   
/*     */   public static ToolTip createToolTip(final Supplier<ItemStack> stackRef) {
/*  94 */     return new ToolTip(new String[0])
/*     */       {
/*     */         public void refresh() {
/*  97 */           delegate().clear();
/*  98 */           ItemStack stack = stackRef.get();
/*  99 */           if (!stack.func_190926_b()) {
/* 100 */             delegate().addAll(GuiUtil.getFormattedTooltip(stack));
/*     */           }
/*     */         }
/*     */       };
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static <D> void drawVerticallyAppending(IGuiPosition element, Iterable<? extends D> iterable, IVerticalAppendingDrawer<D> drawer) {
/* 109 */     double x = element.getX();
/* 110 */     double y = element.getY();
/* 111 */     for (D drawable : iterable) {
/* 112 */       y += drawer.draw(drawable, x, y);
/*     */     }
/*     */   }
/*     */   
/*     */   public static void drawItemStackAt(ItemStack stack, int x, int y) {
/* 117 */     RenderHelper.func_74520_c();
/* 118 */     Minecraft mc = Minecraft.func_71410_x();
/* 119 */     RenderItem itemRender = mc.func_175599_af();
/* 120 */     itemRender.func_184391_a((EntityLivingBase)mc.field_71439_g, stack, x, y);
/* 121 */     itemRender.func_180453_a(mc.field_71466_p, stack, x, y, null);
/* 122 */     RenderHelper.func_74518_a();
/*     */   }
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
/*     */   public static int drawHoveringText(List<String> textLines, int mouseX, int mouseY, int screenWidth, int screenHeight, int maxTextWidth, FontRenderer font) {
/* 146 */     if (!textLines.isEmpty()) {
/* 147 */       GlStateManager.func_179101_C();
/* 148 */       RenderHelper.func_74518_a();
/* 149 */       GlStateManager.func_179140_f();
/* 150 */       GlStateManager.func_179097_i();
/* 151 */       int tooltipTextWidth = 0;
/*     */       
/* 153 */       for (String textLine : textLines) {
/* 154 */         int textLineWidth = font.func_78256_a(textLine);
/*     */         
/* 156 */         if (textLineWidth > tooltipTextWidth) {
/* 157 */           tooltipTextWidth = textLineWidth;
/*     */         }
/*     */       } 
/*     */       
/* 161 */       boolean needsWrap = false;
/*     */       
/* 163 */       int titleLinesCount = 1;
/* 164 */       int tooltipX = mouseX + 12;
/* 165 */       if (tooltipX + tooltipTextWidth + 4 > screenWidth) {
/* 166 */         tooltipX = mouseX - 16 - tooltipTextWidth;
/* 167 */         if (tooltipX < 4) {
/*     */           
/* 169 */           if (mouseX > screenWidth / 2) {
/* 170 */             tooltipTextWidth = mouseX - 12 - 8;
/*     */           } else {
/* 172 */             tooltipTextWidth = screenWidth - 16 - mouseX;
/*     */           } 
/* 174 */           needsWrap = true;
/*     */         } 
/*     */       } 
/*     */       
/* 178 */       if (maxTextWidth > 0 && tooltipTextWidth > maxTextWidth) {
/* 179 */         tooltipTextWidth = maxTextWidth;
/* 180 */         needsWrap = true;
/*     */       } 
/*     */       
/* 183 */       if (needsWrap) {
/* 184 */         int wrappedTooltipWidth = 0;
/* 185 */         List<String> wrappedTextLines = new ArrayList<>();
/* 186 */         for (int i = 0; i < textLines.size(); i++) {
/* 187 */           String textLine = textLines.get(i);
/* 188 */           List<String> wrappedLine = font.func_78271_c(textLine, tooltipTextWidth);
/* 189 */           if (i == 0) {
/* 190 */             titleLinesCount = wrappedLine.size();
/*     */           }
/*     */           
/* 193 */           for (String line : wrappedLine) {
/* 194 */             int lineWidth = font.func_78256_a(line);
/* 195 */             if (lineWidth > wrappedTooltipWidth) {
/* 196 */               wrappedTooltipWidth = lineWidth;
/*     */             }
/* 198 */             wrappedTextLines.add(line);
/*     */           } 
/*     */         } 
/* 201 */         tooltipTextWidth = wrappedTooltipWidth;
/* 202 */         textLines = wrappedTextLines;
/*     */         
/* 204 */         if (mouseX > screenWidth / 2) {
/* 205 */           tooltipX = mouseX - 16 - tooltipTextWidth;
/*     */         } else {
/* 207 */           tooltipX = mouseX + 12;
/*     */         } 
/*     */       } 
/*     */       
/* 211 */       int tooltipY = mouseY - 12;
/* 212 */       int tooltipHeight = 8;
/*     */       
/* 214 */       if (textLines.size() > 1) {
/* 215 */         tooltipHeight += (textLines.size() - 1) * 10;
/* 216 */         if (textLines.size() > titleLinesCount) {
/* 217 */           tooltipHeight += 2;
/*     */         }
/*     */       } 
/*     */       
/* 221 */       if (tooltipY + tooltipHeight + 6 > screenHeight) {
/* 222 */         tooltipY = screenHeight - tooltipHeight - 6;
/*     */       }
/*     */       
/* 225 */       int zLevel = 300;
/* 226 */       int backgroundColor = -267386864;
/* 227 */       GuiUtils.drawGradientRect(300, tooltipX - 3, tooltipY - 4, tooltipX + tooltipTextWidth + 3, tooltipY - 3, -267386864, -267386864);
/*     */       
/* 229 */       GuiUtils.drawGradientRect(300, tooltipX - 3, tooltipY + tooltipHeight + 3, tooltipX + tooltipTextWidth + 3, tooltipY + tooltipHeight + 4, -267386864, -267386864);
/*     */       
/* 231 */       GuiUtils.drawGradientRect(300, tooltipX - 3, tooltipY - 3, tooltipX + tooltipTextWidth + 3, tooltipY + tooltipHeight + 3, -267386864, -267386864);
/*     */       
/* 233 */       GuiUtils.drawGradientRect(300, tooltipX - 4, tooltipY - 3, tooltipX - 3, tooltipY + tooltipHeight + 3, -267386864, -267386864);
/*     */       
/* 235 */       GuiUtils.drawGradientRect(300, tooltipX + tooltipTextWidth + 3, tooltipY - 3, tooltipX + tooltipTextWidth + 4, tooltipY + tooltipHeight + 3, -267386864, -267386864);
/*     */       
/* 237 */       int borderColorStart = 1347420415;
/* 238 */       int borderColorEnd = 1344798847;
/* 239 */       GuiUtils.drawGradientRect(300, tooltipX - 3, tooltipY - 3 + 1, tooltipX - 3 + 1, tooltipY + tooltipHeight + 3 - 1, 1347420415, 1344798847);
/*     */       
/* 241 */       GuiUtils.drawGradientRect(300, tooltipX + tooltipTextWidth + 2, tooltipY - 3 + 1, tooltipX + tooltipTextWidth + 3, tooltipY + tooltipHeight + 3 - 1, 1347420415, 1344798847);
/*     */       
/* 243 */       GuiUtils.drawGradientRect(300, tooltipX - 3, tooltipY - 3, tooltipX + tooltipTextWidth + 3, tooltipY - 3 + 1, 1347420415, 1347420415);
/*     */       
/* 245 */       GuiUtils.drawGradientRect(300, tooltipX - 3, tooltipY + tooltipHeight + 2, tooltipX + tooltipTextWidth + 3, tooltipY + tooltipHeight + 3, 1344798847, 1344798847);
/*     */ 
/*     */       
/* 248 */       for (int lineNumber = 0; lineNumber < textLines.size(); lineNumber++) {
/* 249 */         String line = textLines.get(lineNumber);
/* 250 */         font.func_175063_a(line, tooltipX, tooltipY, -1);
/*     */         
/* 252 */         if (lineNumber + 1 == titleLinesCount) {
/* 253 */           tooltipY += 2;
/*     */         }
/*     */         
/* 256 */         tooltipY += 10;
/*     */       } 
/*     */       
/* 259 */       GlStateManager.func_179145_e();
/* 260 */       GlStateManager.func_179126_j();
/* 261 */       RenderHelper.func_74519_b();
/* 262 */       GlStateManager.func_179091_B();
/* 263 */       return tooltipHeight + 5;
/*     */     } 
/* 265 */     return 0;
/*     */   }
/*     */   
/*     */   public static void drawHorizontalLine(int startX, int endX, int y, int color) {
/* 269 */     if (endX < startX) {
/* 270 */       int i = startX;
/* 271 */       startX = endX;
/* 272 */       endX = i;
/*     */     } 
/* 274 */     Gui.func_73734_a(startX, y, endX + 1, y + 1, color);
/*     */   }
/*     */   
/*     */   public static void drawVerticalLine(int x, int startY, int endY, int color) {
/* 278 */     if (endY < startY) {
/* 279 */       int i = startY;
/* 280 */       startY = endY;
/* 281 */       endY = i;
/*     */     } 
/* 283 */     Gui.func_73734_a(x, startY + 1, x + 1, endY, color);
/*     */   }
/*     */   
/*     */   public static void drawRect(IGuiArea area, int colour) {
/* 287 */     int xMin = (int)area.getX();
/* 288 */     int yMin = (int)area.getY();
/* 289 */     int xMax = (int)area.getEndX();
/* 290 */     int yMax = (int)area.getEndY();
/* 291 */     Gui.func_73734_a(xMin, yMin, xMax, yMax, colour);
/*     */   }
/*     */ 
/*     */   
/*     */   public static void drawTexturedModalRect(double posX, double posY, double textureX, double textureY, double width, double height) {
/* 296 */     int x = MathHelper.func_76128_c(posX);
/* 297 */     int y = MathHelper.func_76128_c(posY);
/* 298 */     int u = MathHelper.func_76128_c(textureX);
/* 299 */     int v = MathHelper.func_76128_c(textureY);
/* 300 */     int w = MathHelper.func_76128_c(width);
/* 301 */     int h = MathHelper.func_76128_c(height);
/* 302 */     GuiScreen guiScreen = (Minecraft.func_71410_x()).field_71462_r;
/* 303 */     guiScreen.func_73729_b(x, y, u, v, w, h);
/*     */   }
/*     */   
/*     */   public static void drawFluid(IGuiArea position, Tank tank) {
/* 307 */     drawFluid(position, tank.getFluidForRender(), tank.getCapacity());
/*     */   }
/*     */   
/*     */   public static void drawFluid(IGuiArea position, FluidStack fluid, int capacity) {
/* 311 */     if (fluid == null || fluid.amount <= 0)
/* 312 */       return;  drawFluid(position, fluid, fluid.amount, capacity);
/*     */   }
/*     */   public static void drawFluid(IGuiArea position, FluidStack fluid, int amount, int capacity) {
/*     */     double startY, endY;
/* 316 */     if (fluid == null || amount <= 0)
/*     */       return; 
/* 318 */     double height = amount * position.getHeight() / capacity;
/*     */     
/* 320 */     double startX = position.getX();
/*     */     
/* 322 */     double endX = startX + position.getWidth();
/*     */ 
/*     */     
/* 325 */     if (fluid.getFluid().isGaseous(fluid)) {
/* 326 */       startY = position.getY() + height;
/* 327 */       endY = position.getY();
/*     */     } else {
/* 329 */       startY = position.getEndY();
/* 330 */       endY = startY - height;
/*     */     } 
/*     */     
/* 333 */     FluidRenderer.drawFluidForGui(fluid, startX, startY, endX, endY);
/*     */   }
/*     */   
/*     */   public static AutoGlScissor scissor(double x, double y, double width, double height) {
/* 337 */     return scissor((IGuiArea)new GuiRectangle(x, y, width, height));
/*     */   }
/*     */   
/*     */   public static AutoGlScissor scissor(IGuiArea area) {
/* 341 */     final GuiRectangle rect = area.asImmutable();
/* 342 */     if (scissorRegions.isEmpty()) {
/* 343 */       GL11.glEnable(3089);
/*     */     }
/* 345 */     scissorRegions.push(rect);
/* 346 */     scissor0();
/* 347 */     return new AutoGlScissor()
/*     */       {
/*     */         public void close() {
/* 350 */           GuiRectangle last = GuiUtil.scissorRegions.pop();
/* 351 */           if (last != rect) {
/* 352 */             throw new IllegalStateException("Popped rectangles in the wrong order!");
/*     */           }
/* 354 */           GuiRectangle next = GuiUtil.scissorRegions.peek();
/* 355 */           if (next == null) {
/* 356 */             GL11.glDisable(3089);
/*     */           } else {
/* 358 */             GuiUtil.scissor0();
/*     */           } 
/*     */         }
/*     */       };
/*     */   }
/*     */   
/*     */   private static void scissor0() {
/* 365 */     GuiRectangle total = null;
/* 366 */     for (GuiRectangle rect2 : scissorRegions) {
/* 367 */       if (total == null) {
/* 368 */         total = rect2;
/*     */         continue;
/*     */       } 
/* 371 */       double minX = Math.max(total.x, rect2.x);
/* 372 */       double minY = Math.max(total.y, rect2.y);
/* 373 */       double maxX = Math.min(total.getEndX(), rect2.getEndX());
/* 374 */       double maxY = Math.min(total.getEndY(), rect2.getEndY());
/* 375 */       total = new GuiRectangle(minX, minY, maxX - minX, maxY - minY);
/*     */     } 
/* 377 */     if (total == null) {
/* 378 */       throw new IllegalStateException("Cannot call scissor0 when there are no more regions!");
/*     */     }
/* 380 */     scissor0((IGuiArea)total);
/*     */   }
/*     */   
/*     */   private static void scissor0(IGuiArea area) {
/* 384 */     scissor0(area.getX(), area.getY(), area.getWidth(), area.getHeight());
/*     */   }
/*     */   
/*     */   private static void scissor0(double x, double y, double width, double height) {
/* 388 */     Minecraft mc = Minecraft.func_71410_x();
/* 389 */     ScaledResolution res = new ScaledResolution(mc);
/* 390 */     double scaleW = mc.field_71443_c / res.func_78327_c();
/* 391 */     double scaleH = mc.field_71440_d / res.func_78324_d();
/* 392 */     int rx = (int)(x * scaleW);
/* 393 */     int ry = (int)(mc.field_71440_d - (y + height) * scaleH);
/* 394 */     GL11.glScissor(rx, ry, (int)(width * scaleW), (int)(height * scaleH));
/*     */   }
/*     */   
/*     */   public static ISprite subRelative(ISprite sprite, double u, double v, double width, double height, double size) {
/* 398 */     return subRelative(sprite, u / size, v / size, width / size, height / size);
/*     */   }
/*     */ 
/*     */   
/*     */   public static ISprite subAbsolute(ISprite sprite, double uMin, double vMin, double uMax, double vMax, double spriteSize) {
/* 403 */     double size = spriteSize;
/* 404 */     return subAbsolute(sprite, uMin / size, vMin / size, uMax / size, vMax / size);
/*     */   }
/*     */   
/*     */   public static ISprite subRelative(ISprite sprite, double u, double v, double width, double height) {
/* 408 */     return subAbsolute(sprite, u, v, u + width, v + height);
/*     */   }
/*     */   
/*     */   public static ISprite subAbsolute(ISprite sprite, double uMin, double vMin, double uMax, double vMax) {
/* 412 */     if (uMin == 0.0D && vMin == 0.0D && uMax == 1.0D && vMax == 1.0D) {
/* 413 */       return sprite;
/*     */     }
/* 415 */     return (ISprite)new SubSprite(sprite, uMin, vMin, uMax, vMax);
/*     */   }
/*     */   
/*     */   public static SpriteNineSliced slice(ISprite sprite, int uMin, int vMin, int uMax, int vMax, int textureSize) {
/* 419 */     return new SpriteNineSliced(sprite, uMin, vMin, uMax, vMax, textureSize);
/*     */   }
/*     */ 
/*     */   
/*     */   public static SpriteNineSliced slice(ISprite sprite, double uMin, double vMin, double uMax, double vMax, double scale) {
/* 424 */     return new SpriteNineSliced(sprite, uMin, vMin, uMax, vMax, scale);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static List<String> getFormattedTooltip(ItemStack stack) {
/* 434 */     List<String> list = getUnFormattedTooltip(stack);
/*     */     
/* 436 */     if (!list.isEmpty()) {
/* 437 */       list.set(0, (stack.func_77953_t()).field_77937_e + (String)list.get(0));
/*     */     }
/*     */     
/* 440 */     for (int i = 1; i < list.size(); i++) {
/* 441 */       list.set(i, TextFormatting.GRAY + (String)list.get(i));
/*     */     }
/*     */     
/* 444 */     return list;
/*     */   }
/*     */   
/*     */   public static List<String> getUnFormattedTooltip(ItemStack stack) {
/* 448 */     Minecraft mc = Minecraft.func_71410_x();
/* 449 */     List<String> list = stack.func_82840_a((EntityPlayer)mc.field_71439_g, getTooltipFlags());
/* 450 */     if (list.isEmpty()) {
/* 451 */       return Collections.singletonList(getStackDisplayName(stack));
/*     */     }
/* 453 */     return list;
/*     */   }
/*     */   
/*     */   public static String getStackDisplayName(ItemStack stack) {
/* 457 */     String name = stack.func_82833_r();
/* 458 */     if (name == null) {
/*     */ 
/*     */       
/* 461 */       Item item = stack.func_77973_b();
/* 462 */       String info = item.getRegistryName() + " " + item.getClass() + " (" + stack.serializeNBT() + ")";
/* 463 */       BCLog.logger.warn("[lib.guide] Found null display name! " + info);
/* 464 */       name = "!!NULL stack.getDisplayName(): " + info;
/*     */     } 
/* 466 */     return name;
/*     */   }
/*     */   
/*     */   private static ITooltipFlag getTooltipFlags() {
/* 470 */     boolean adv = (Minecraft.func_71410_x()).field_71474_y.field_82882_x;
/* 471 */     return adv ? (ITooltipFlag)ITooltipFlag.TooltipFlags.ADVANCED : (ITooltipFlag)ITooltipFlag.TooltipFlags.NORMAL;
/*     */   }
/*     */ 
/*     */   
/*     */   public static WrappedTextData getWrappedTextData(String text, IFontRenderer fontRenderer, int maxWidth, boolean shadow, float scale) {
/* 476 */     List<String> lines = fontRenderer.wrapString(text, maxWidth, shadow, scale);
/* 477 */     return new WrappedTextData(fontRenderer, lines.<String>toArray(new String[0]), shadow, scale, maxWidth, 
/* 478 */         (int)((lines.size() * fontRenderer.getFontHeight("Ly")) * scale));
/*     */   }
/*     */   @FunctionalInterface
/*     */   public static interface IVerticalAppendingDrawer<D> {
/*     */     double draw(D param1D, double param1Double1, double param1Double2); }
/*     */   public static interface AutoGlScissor extends AutoCloseable {
/*     */     void close(); }
/*     */   public static class WrappedTextData { public final IFontRenderer renderer;
/*     */     public final String[] lines;
/*     */     public final float scale;
/*     */     
/*     */     public WrappedTextData(IFontRenderer renderer, String[] lines, boolean shadow, float scale, int width, int height) {
/* 490 */       this.renderer = renderer;
/* 491 */       this.lines = lines;
/* 492 */       this.shadow = shadow;
/* 493 */       this.scale = scale;
/* 494 */       this.width = width;
/* 495 */       this.height = height;
/*     */     }
/*     */     public final boolean shadow; public final int width; public final int height;
/*     */     public void drawAt(int x, int y, int colour, boolean centered) {
/* 499 */       for (String line : this.lines) {
/* 500 */         this.renderer.drawString(line, x, y, colour, this.shadow, centered, this.scale);
/* 501 */         y = (int)(y + this.renderer.getFontHeight(line) * this.scale);
/*     */       } 
/*     */     } }
/*     */ 
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\lib\misc\GuiUtil.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
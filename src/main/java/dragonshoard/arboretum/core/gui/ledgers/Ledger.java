
package dragonshoard.arboretum.core.gui.ledgers;

import java.awt.Rectangle;
import java.util.List;

import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.config.SessionVars;
import dragonshoard.arboretum.core.gui.GuiForestry;
import dragonshoard.arboretum.core.render.ForestryResource;
import dragonshoard.arboretum.core.render.TextureManagerForestry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class Ledger {

    protected static final int minWidth = 24;
    public static final int minHeight = 24;

    protected final int maxWidth;
    protected final int maxTextWidth;
    protected int maxHeight = 24;

    private static final ResourceLocation ledgerTextureRight =
            new ForestryResource(Constants.TEXTURE_PATH_GUI + "/ledger.png");
    private static final ResourceLocation ledgerTextureLeft =
            new ForestryResource(Constants.TEXTURE_PATH_GUI + "/ledger_left.png");

    protected final LedgerManager manager;

    private final int fontColorHeader;
    private final int fontColorText;
    private final int fontColorSubheader;
    private final int overlayColor;

    private boolean open;

    public int currentShiftX = 0;
    public int currentShiftY = 0;

    protected float currentWidth = minWidth;
    protected float currentHeight = minHeight;

    private int x;
    private int y;

    private final ResourceLocation texture;

    protected Ledger(LedgerManager manager, String name) {
        this(manager, name, true);
    }

    protected Ledger(LedgerManager manager, String name, boolean rightSide) {
        this.manager = manager;
        texture = rightSide ? ledgerTextureRight : ledgerTextureLeft;

        fontColorHeader = manager.gui.getFontColor().get("ledger." + name + ".header");
        fontColorSubheader = manager.gui.getFontColor().get("ledger." + name + ".subheader");
        fontColorText = manager.gui.getFontColor().get("ledger." + name + ".text");
        overlayColor = manager.gui.getFontColor().get("ledger." + name + ".background");

        maxWidth = Math.min(124, manager.getMaxWidth());
        maxTextWidth = maxWidth - 18;
    }

    public Rectangle getArea() {
        GuiForestry gui = manager.gui;
        return new Rectangle(
                gui.getGuiLeft() + x,
                gui.getGuiTop() + y,
                (int) currentWidth,
                (int) currentHeight
        );
    }

    private static final float msPerUpdate = 16.667f;
    private long lastUpdateTime = 0;

    public void update() {
        long updateTime;

        if (lastUpdateTime == 0) {
            lastUpdateTime = System.currentTimeMillis();
            updateTime = lastUpdateTime + Math.round(msPerUpdate);
        } else {
            updateTime = System.currentTimeMillis();
        }

        float moveAmount =
                Config.guiTabSpeed * (updateTime - lastUpdateTime) / msPerUpdate;

        lastUpdateTime = updateTime;

        if (open && currentWidth < maxWidth) {
            currentWidth = Math.min(maxWidth, currentWidth + moveAmount);
        } else if (!open && currentWidth > minWidth) {
            currentWidth = Math.max(minWidth, currentWidth - moveAmount);
        }

        if (open && currentHeight < maxHeight) {
            currentHeight = Math.min(maxHeight, currentHeight + moveAmount);
        } else if (!open && currentHeight > minHeight) {
            currentHeight = Math.max(minHeight, currentHeight - moveAmount);
        }
    }

    public int getHeight() {
        return Math.round(currentHeight);
    }

    public int getWidth() {
        return Math.round(currentWidth);
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public final void draw() {
        draw(x, y);
    }

    public abstract void draw(int x, int y);

    public abstract String getTooltip();

    public boolean handleMouseClicked(int x, int y, int mouseButton) {
        return false;
    }

    public boolean intersects(int mouseX, int mouseY) {
        return mouseX >= currentShiftX
                && mouseX <= currentShiftX + currentWidth
                && mouseY >= currentShiftY
                && mouseY <= currentShiftY + getHeight();
    }

    public void setFullyOpen() {
        open = true;
        currentWidth = maxWidth;
        currentHeight = maxHeight;
    }

    public void toggleOpen() {
        if (open) {
            open = false;
            SessionVars.setOpenedLedger(null);
        } else {
            open = true;
            SessionVars.setOpenedLedger(getClass());
        }
    }

    public boolean isVisible() {
        return true;
    }

    public boolean isOpen() {
        return open;
    }

    protected boolean isFullyOpened() {
        return currentWidth >= maxWidth;
    }

    public void onGuiClosed() {
    }

    protected void drawBackground(GuiGraphics graphics, int x, int y) {
        float red = ((overlayColor >> 16) & 255) / 255.0F;
        float green = ((overlayColor >> 8) & 255) / 255.0F;
        float blue = (overlayColor & 255) / 255.0F;

        graphics.setColor(red, green, blue, 1.0F);

        int height = getHeight();
        int width = getWidth();

        graphics.blit(texture, x, y + 4, 0, 256 - height + 4, 4, height - 4);
        graphics.blit(texture, x + 4, y, 256 - width + 4, 0, width - 4, 4);
        graphics.blit(texture, x, y, 0, 0, 4, 4);
        graphics.blit(
                texture,
                x + 4,
                y + 4,
                256 - width + 4,
                256 - height + 4,
                width - 4,
                height - 4
        );

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    protected void drawSprite(GuiGraphics graphics, TextureAtlasSprite sprite, int x, int y) {
        graphics.blit(x, y, 0, 16, 16, sprite);
    }

    protected void drawSprite(
            GuiGraphics graphics,
            ResourceLocation textureMap,
            TextureAtlasSprite sprite,
            int x,
            int y) {
        graphics.blit(x, y, 0, 16, 16, sprite);
    }

    protected int drawHeader(GuiGraphics graphics, String string, int x, int y) {
        return drawShadowText(graphics, string, x, y, fontColorHeader);
    }

    protected int drawSubheader(GuiGraphics graphics, String string, int x, int y) {
        return drawShadowText(graphics, string, x, y, fontColorSubheader);
    }

    protected int drawShadowText(GuiGraphics graphics, String string, int x, int y, int color) {
        return drawSplitText(graphics, string, x, y, maxTextWidth, color, true);
    }

    protected int drawSplitText(GuiGraphics graphics, String string, int x, int y, int width) {
        return drawSplitText(graphics, string, x, y, width, fontColorText, false);
    }

    protected int drawSplitText(
            GuiGraphics graphics,
            String string,
            int x,
            int y,
            int width,
            int color,
            boolean shadow) {
        Font font = Minecraft.getInstance().font;
        int originalY = y;

        List<net.minecraft.network.chat.FormattedText> lines =
                font.getSplitter().splitLines(
                        string,
                        width,
                        net.minecraft.network.chat.Style.EMPTY
                );

        for (net.minecraft.network.chat.FormattedText line : lines) {
            graphics.drawString(font, line.getString(), x, y, color, shadow);
            y += font.lineHeight;
        }

        return y - originalY;
    }

    protected int drawText(GuiGraphics graphics, String string, int x, int y) {
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, string, x, y, fontColorText);
        return font.lineHeight;
    }
}

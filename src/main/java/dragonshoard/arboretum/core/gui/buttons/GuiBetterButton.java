package dragonshoard.arboretum.core.gui.buttons;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.tooltips.IToolTipProvider;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import dragonshoard.arboretum.core.render.ForestryResource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.client.gui.narration.NarrationElementOutput;

public class GuiBetterButton extends AbstractWidget implements IToolTipProvider {
    public static final ResourceLocation TEXTURE =
        new ForestryResource(Constants.TEXTURE_PATH_GUI + "/buttons.png");

    protected IButtonTextureSet texture;

    @Nullable
    private ToolTip toolTip;

    private boolean useTexWidth = false;
    private Runnable onPress = () -> {};

    public GuiBetterButton(int id, int x, int y, IButtonTextureSet texture) {
        super(x, y, texture.getWidth(), texture.getHeight(), Component.empty());
        this.texture = texture;
        this.useTexWidth = true;
    }

    public GuiBetterButton setTexture(IButtonTextureSet texture) {
        this.texture = texture;
        setWidth(texture.getWidth());
        setHeight(texture.getHeight());
        return this;
    }

    public GuiBetterButton setUseTextureWidth() {
        this.useTexWidth = true;
        return this;
    }

    public GuiBetterButton setGuiWidth(int width) {
        setWidth(width);
        this.useTexWidth = false;
        return this;
    }

    public GuiBetterButton setLabel(String label) {
        setMessage(Component.literal(label));
        return this;
    }

    public GuiBetterButton setOnPress(Runnable onPress) {
        this.onPress = onPress != null ? onPress : () -> {};
        return this;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return texture.getHeight();
    }

    public int getTextColor(boolean mouseOver) {
        if (!active) {
            return 0xffa0a0a0;
        } else if (mouseOver) {
            return 0xffffa0;
        }
        return 0xe0e0e0;
    }

    public boolean isMouseOverButton(int mouseX, int mouseY) {
        return mouseX >= getX()
            && mouseY >= getY()
            && mouseX < getX() + getWidth()
            && mouseY < getY() + getHeight();
    }

    @Override
    protected void renderWidget(
        GuiGraphics graphics,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        if (!visible) {
            return;
        }

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        int xOffset = texture.getX();
        int yOffset = texture.getY();
        int textureHeight = texture.getHeight();
        int textureWidth = texture.getWidth();

        boolean mouseOver = isMouseOverButton(mouseX, mouseY);
        int hoverState = getState(mouseOver);

        int x = getX();
        int y = getY();

        if (useTexWidth) {
            graphics.blit(
                TEXTURE,
                x,
                y,
                xOffset,
                yOffset + hoverState * textureHeight,
                textureWidth,
                textureHeight
            );
        } else {
            int leftWidth = width / 2;
            int rightWidth = width - leftWidth;

            graphics.blit(
                TEXTURE,
                x,
                y,
                xOffset,
                yOffset + hoverState * textureHeight,
                leftWidth,
                textureHeight
            );

            graphics.blit(
                TEXTURE,
                x + leftWidth,
                y,
                xOffset + textureWidth - rightWidth,
                yOffset + hoverState * textureHeight,
                rightWidth,
                textureHeight
            );
        }

        graphics.drawCenteredString(
            Minecraft.getInstance().font,
            getMessage(),
            x + getWidth() / 2,
            y + (textureHeight - 8) / 2,
            getTextColor(mouseOver)
        );

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private int getState(boolean mouseOver) {
        if (!active) {
            return 0;
        }
        return mouseOver ? 2 : 1;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (active && visible) {
            onPress.run();
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration) {
        defaultButtonNarrationText(narration);
    }

    @Nullable
    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        return toolTip;
    }

    public void setToolTip(ToolTip tips) {
        this.toolTip = tips;
    }

    @Override
    public boolean isToolTipVisible() {
        return visible;
    }

    public boolean isMouseOver(int mouseX, int mouseY) {
        return isMouseOverButton(mouseX, mouseY);
    }
}
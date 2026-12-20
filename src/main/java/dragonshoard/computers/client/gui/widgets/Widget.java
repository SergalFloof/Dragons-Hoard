package dragonshoard.computers.client.gui.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public abstract class Widget
{
    private WidgetContainer m_parent;
    private boolean m_visible;
    private int m_xPosition;
    private int m_yPosition;
    private int m_width;
    private int m_height;

    protected Widget(int x, int y, int width, int height)
    {
        m_parent = null;
        m_visible = true;
        m_xPosition = x;
        m_yPosition = y;
        m_width = width;
        m_height = height;
    }

    public WidgetContainer getRoot()
    {
        if (m_parent != null)
        {
            return m_parent.getRoot();
        }
        else if (this instanceof WidgetContainer)
        {
            return (WidgetContainer) this;
        }

        return null;
    }

    public WidgetContainer getParent()
    {
        return m_parent;
    }

    public void setParent(WidgetContainer parent)
    {
        m_parent = parent;
    }

    public boolean isObscured()
    {
        if (m_parent != null)
        {
            Widget parentModalWidget = m_parent.getModalWidget();

            if (parentModalWidget == null)
            {
                return m_parent.isObscured();
            }
            else
            {
                return parentModalWidget != this;
            }
        }

        return false;
    }

    public boolean isVisible()
    {
        return m_visible && (m_parent == null || m_parent.isVisible());
    }

    public void setVisible(boolean visible)
    {
        m_visible = visible;
    }

    public int getXPosition()
    {
        return m_xPosition;
    }

    public int getYPosition()
    {
        return m_yPosition;
    }

    public int getAbsoluteXPosition()
    {
        return m_xPosition + (m_parent != null ? m_parent.getAbsoluteXPosition() : 0);
    }

    public int getAbsoluteYPosition()
    {
        return m_yPosition + (m_parent != null ? m_parent.getAbsoluteYPosition() : 0);
    }

    public int getWidth()
    {
        return m_width;
    }

    public int getHeight()
    {
        return m_height;
    }

    public void setPosition(int x, int y)
    {
        m_xPosition = x;
        m_yPosition = y;
    }

    public void resize(int width, int height)
    {
        m_width = width;
        m_height = height;
    }

    public void update()
    {
    }

    public void draw(
        Minecraft mc,
        GuiGraphics graphics,
        int xOrigin,
        int yOrigin,
        int mouseX,
        int mouseY
    )
    {
    }

    public void drawForeground(
        Minecraft mc,
        GuiGraphics graphics,
        int xOrigin,
        int yOrigin,
        int mouseX,
        int mouseY
    )
    {
    }

    public void modifyMousePosition(MousePos pos)
    {
    }

    public void handleMouseInput(int mouseX, int mouseY)
    {
    }

    public void handleKeyboardInput()
    {
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
    }

    public void keyTyped(char c, int k)
    {
    }

    public boolean suppressItemTooltips(
        Minecraft mc,
        int xOrigin,
        int yOrigin,
        int mouseX,
        int mouseY
    )
    {
        return false;
    }

    public boolean suppressKeyPress(char c, int k)
    {
        return false;
    }

    protected void drawFullImage(
        GuiGraphics graphics,
        ResourceLocation texture,
        int x,
        int y,
        int width,
        int height,
        int textureWidth,
        int textureHeight
    )
    {
        graphics.blit(
            texture,
            x,
            y,
            0,
            0,
            width,
            height,
            textureWidth,
            textureHeight
        );
    }

    protected void drawT3(
        GuiGraphics graphics,
        ResourceLocation texture,
        int x,
        int y,
        int width,
        int height,
        int u,
        int v,
        int textureWidth,
        int textureHeight
    )
    {
        int partWidth = textureWidth / 3;

        if (partWidth <= 0)
        {
            return;
        }

        graphics.blit(
            texture,
            x,
            y,
            u,
            v,
            partWidth,
            height,
            textureWidth,
            textureHeight
        );

        int middleWidth = Math.max(width - 2 * partWidth, 0);

        for (int offset = 0; offset < middleWidth; offset += partWidth)
        {
            int drawWidth = Math.min(partWidth, middleWidth - offset);

            graphics.blit(
                texture,
                x + partWidth + offset,
                y,
                u + partWidth,
                v,
                drawWidth,
                height,
                textureWidth,
                textureHeight
            );
        }

        graphics.blit(
            texture,
            x + width - partWidth,
            y,
            u + textureWidth - partWidth,
            v,
            partWidth,
            height,
            textureWidth,
            textureHeight
        );
    }

    protected void drawT9(
        GuiGraphics graphics,
        ResourceLocation texture,
        int x,
        int y,
        int width,
        int height,
        int u,
        int v,
        int textureWidth,
        int textureHeight
    )
    {
        int partHeight = textureHeight / 3;

        if (partHeight <= 0)
        {
            return;
        }

        drawT3(
            graphics,
            texture,
            x,
            y,
            width,
            partHeight,
            u,
            v,
            textureWidth,
            partHeight
        );

        int middleHeight = Math.max(height - 2 * partHeight, 0);

        for (int offset = 0; offset < middleHeight; offset += partHeight)
        {
            int drawHeight = Math.min(partHeight, middleHeight - offset);

            drawT3(
                graphics,
                texture,
                x,
                y + partHeight + offset,
                width,
                drawHeight,
                u,
                v + partHeight,
                textureWidth,
                partHeight
            );
        }

        drawT3(
            graphics,
            texture,
            x,
            y + height - partHeight,
            width,
            partHeight,
            u,
            v + textureHeight - partHeight,
            textureWidth,
            partHeight
        );
    }

    protected void drawInsetBorder(
        GuiGraphics graphics,
        int x,
        int y,
        int width,
        int height
    )
    {
        graphics.fill(x, y, x + width, y + 1, 0xff363636);
        graphics.fill(x, y, x + 1, y + height, 0xff363636);

        graphics.fill(
            x + 1,
            y + height - 1,
            x + width,
            y + height,
            0xffffffff
        );

        graphics.fill(
            x + width - 1,
            y + 1,
            x + width,
            y + height,
            0xffffffff
        );

        graphics.fill(x, y + height - 1, x + 1, y + height, 0xff8a8a8a);
        graphics.fill(x + width - 1, y, x + width, y + 1, 0xff8a8a8a);
    }

    protected void drawFlatBorder(
        GuiGraphics graphics,
        int x,
        int y,
        int width,
        int height,
        int colour
    )
    {
        colour |= 0xff000000;

        graphics.fill(x, y, x + width, y + 1, colour);
        graphics.fill(x, y, x + 1, y + height, colour);
        graphics.fill(x, y + height - 1, x + width, y + height, colour);
        graphics.fill(x + width - 1, y, x + width, y + height, colour);
    }

    protected void drawTooltip(
        GuiGraphics graphics,
        String line,
        int x,
        int y
    )
    {
        drawTooltip(graphics, new String[]{line}, x, y);
    }

    protected void drawTooltip(
    	    GuiGraphics graphics,
    	    String[] lines,
    	    int x,
    	    int y
    	)
    	{
    	    Minecraft mc = Minecraft.getInstance();

    	    if (mc.screen == null || lines == null || lines.length == 0)
    	    {
    	        return;
    	    }

    	    for (String line : lines)
    	    {
    	        graphics.renderTooltip(
    	            mc.font,
    	            Component.literal(line),
    	            x,
    	            y
    	        );
    	        y += 10;
    	    }
    	}

    protected void drawItemStack(
        GuiGraphics graphics,
        int x,
        int y,
        @Nonnull ItemStack stack
    )
    {
        if (!stack.isEmpty())
        {
            graphics.renderItem(stack, x, y);
            graphics.renderItemDecorations(Minecraft.getInstance().font, stack, x, y);
        }
    }

    protected void drawString(
        GuiGraphics graphics,
        String text,
        int x,
        int y,
        int colour
    )
    {
        graphics.drawString(
            Minecraft.getInstance().font,
            text,
            x,
            y,
            colour
        );
    }

    protected int getStringWidth(String text)
    {
        return Minecraft.getInstance().font.width(text);
    }

    protected void playClickSound()
    {
        Minecraft.getInstance()
            .getSoundManager()
            .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
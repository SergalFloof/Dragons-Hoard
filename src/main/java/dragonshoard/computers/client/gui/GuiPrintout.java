package dragonshoard.computers.client.gui;

import dragonshoard.computers.core.terminal.TextBuffer;
import dragonshoard.computers.shared.media.inventory.ContainerHeldItem;
import dragonshoard.computers.shared.media.items.ItemPrintout;
import dragonshoard.computers.shared.util.Palette;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LightTexture;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import org.lwjgl.glfw.GLFW;

public class GuiPrintout extends AbstractContainerScreen<ContainerHeldItem>
{
    private static final ResourceLocation BACKGROUND =
        new ResourceLocation("dragons_computers", "textures/gui/printout.png");

    private static final int PRINT_WIDTH = 172;
    private static final int PRINT_HEIGHT = 209;

    private final boolean book;
    private final int pages;
    private final TextBuffer[] text;
    private final TextBuffer[] colours;
    private final FixedWidthFontRenderer fontRenderer;

    private int page;

    public GuiPrintout(
        ContainerHeldItem menu,
        Inventory playerInventory
    )
    {
        super(menu, playerInventory, Component.empty());

        fontRenderer = new FixedWidthFontRenderer(Minecraft.getInstance().textureManager);

        book = ItemPrintout.getType(menu.getStack()) == ItemPrintout.Type.Book;

        String[] pageText = ItemPrintout.getText(menu.getStack());
        text = new TextBuffer[pageText.length];

        for (int i = 0; i < text.length; i++)
        {
            text[i] = new TextBuffer(pageText[i]);
        }

        String[] pageColours = ItemPrintout.getColours(menu.getStack());
        colours = new TextBuffer[pageColours.length];

        for (int i = 0; i < colours.length; i++)
        {
            colours[i] = new TextBuffer(pageColours[i]);
        }

        pages = Math.max(text.length / ItemPrintout.LINES_PER_PAGE, 1);
        page = 0;

        imageWidth = PRINT_WIDTH;
        imageHeight = PRINT_HEIGHT;
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    protected void renderBg(
        GuiGraphics graphics,
        float partialTick,
        int mouseX,
        int mouseY
    )
    {
        // The printout has its own custom background rendering.
    }

    @Override
    protected void renderLabels(
        GuiGraphics graphics,
        int mouseX,
        int mouseY
    )
    {
        // No standard container labels.
    }

    @Override
    public void render(
        GuiGraphics graphics,
        int mouseX,
        int mouseY,
        float partialTick
    )
    {
        super.render(graphics, mouseX, mouseY, partialTick);

        renderPrintout(graphics);
    }

    private void renderPrintout(GuiGraphics graphics)
    {
        int startY = (height - PRINT_HEIGHT) / 2;
        int startX = (width - (PRINT_WIDTH + (pages - 1) * 8)) / 2;

        // Draw the book border.
        if (book)
        {
            graphics.blit(
                BACKGROUND,
                startX - 8,
                startY - 8,
                PRINT_WIDTH + 48,
                0,
                12,
                PRINT_HEIGHT + 24
            );

            graphics.blit(
                BACKGROUND,
                startX + PRINT_WIDTH + (pages - 1) * 8 - 4,
                startY - 8,
                PRINT_WIDTH + 60,
                0,
                12,
                PRINT_HEIGHT + 24
            );

            graphics.blit(
                BACKGROUND,
                startX,
                startY - 8,
                0,
                PRINT_HEIGHT,
                PRINT_WIDTH,
                12
            );

            graphics.blit(
                BACKGROUND,
                startX,
                startY + PRINT_HEIGHT - 4,
                0,
                PRINT_HEIGHT + 12,
                PRINT_WIDTH,
                12
            );

            for (int n = 1; n < pages; n++)
            {
                graphics.blit(
                    BACKGROUND,
                    startX + (n - 1) * 8,
                    startY - 8,
                    0,
                    PRINT_HEIGHT,
                    8,
                    12
                );

                graphics.blit(
                    BACKGROUND,
                    startX + (n - 1) * 8,
                    startY + PRINT_HEIGHT - 4,
                    0,
                    PRINT_HEIGHT + 12,
                    8,
                    12
                );
            }
        }

        // Left half of the printout.
        if (page == 0)
        {
            graphics.blit(
                BACKGROUND,
                startX,
                startY,
                24,
                0,
                PRINT_WIDTH / 2,
                PRINT_HEIGHT
            );

            graphics.blit(
                BACKGROUND,
                startX,
                startY,
                0,
                0,
                12,
                PRINT_HEIGHT
            );
        }
        else
        {
            graphics.blit(
                BACKGROUND,
                startX,
                startY,
                0,
                0,
                12,
                PRINT_HEIGHT
            );

            for (int n = 1; n < page; n++)
            {
                graphics.blit(
                    BACKGROUND,
                    startX + n * 8,
                    startY,
                    12,
                    0,
                    12,
                    PRINT_HEIGHT
                );
            }

            graphics.blit(
                BACKGROUND,
                startX + page * 8,
                startY,
                24,
                0,
                PRINT_WIDTH / 2,
                PRINT_HEIGHT
            );
        }

        // Right half of the printout.
        if (page == pages - 1)
        {
            graphics.blit(
                BACKGROUND,
                startX + page * 8 + PRINT_WIDTH / 2,
                startY,
                24 + PRINT_WIDTH / 2,
                0,
                PRINT_WIDTH / 2,
                PRINT_HEIGHT
            );

            graphics.blit(
                BACKGROUND,
                startX + page * 8 + PRINT_WIDTH - 12,
                startY,
                24 + PRINT_WIDTH + 12,
                0,
                12,
                PRINT_HEIGHT
            );
        }
        else
        {
            graphics.blit(
                BACKGROUND,
                startX + (pages - 1) * 8 + PRINT_WIDTH - 12,
                startY,
                24 + PRINT_WIDTH + 12,
                0,
                12,
                PRINT_HEIGHT
            );

            for (int n = pages - 2; n >= page; n--)
            {
                graphics.blit(
                    BACKGROUND,
                    startX + n * 8 + PRINT_WIDTH - 12,
                    startY,
                    24 + PRINT_WIDTH,
                    0,
                    12,
                    PRINT_HEIGHT
                );
            }

            graphics.blit(
                BACKGROUND,
                startX + page * 8 + PRINT_WIDTH / 2,
                startY,
                24 + PRINT_WIDTH / 2,
                0,
                PRINT_WIDTH / 2,
                PRINT_HEIGHT
            );
        }

        graphics.flush();

        int x = startX + page * 8 + 13;
        int y = startY + 11;

        MultiBufferSource.BufferSource buffers = graphics.bufferSource();
        VertexConsumer glyphs = buffers.getBuffer(FixedWidthFontRenderer.PRINTOUT_TEXT);
        var matrix = graphics.pose().last().pose();

        for (int line = 0; line < ItemPrintout.LINES_PER_PAGE; line++)
        {
            int lineIndex = ItemPrintout.LINES_PER_PAGE * page + line;

            if (lineIndex >= 0 && lineIndex < text.length)
            {
                fontRenderer.drawString(
                    glyphs,
                    matrix,
                    text[lineIndex],
                    x,
                    y,
                    colours[lineIndex],
                    Palette.DEFAULT,
                    LightTexture.FULL_BRIGHT
                );
            }

            y += FixedWidthFontRenderer.FONT_HEIGHT;
        }

        buffers.endBatch(FixedWidthFontRenderer.PRINTOUT_TEXT);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (keyCode == GLFW.GLFW_KEY_RIGHT)
        {
            if (page < pages - 1)
            {
                page++;
            }

            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_LEFT)
        {
            if (page > 0)
            {
                page--;
            }

            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(
        double mouseX,
        double mouseY,
        double scrollDelta
    )
    {
        if (scrollDelta < 0)
        {
            if (page < pages - 1)
            {
                page++;
            }

            return true;
        }

        if (scrollDelta > 0)
        {
            if (page > 0)
            {
                page--;
            }

            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, scrollDelta);
    }
}
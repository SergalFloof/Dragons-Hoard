
package dragonshoard.arboretum.book.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.book.IBookCategory;
import dragonshoard.arboretum.api.book.IForesterBook;
import dragonshoard.arboretum.book.gui.buttons.GuiButtonBookCategory;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.core.client.gui.Drawable;

@OnlyIn(Dist.CLIENT)
public class GuiForestryBookCategories extends GuiForesterBook {

    public static final Drawable LOGO = new Drawable(
            new ResourceLocation(Constants.ASSETS, "textures/gui/almanac/logo.png"),
            0, 0,
            256, 58,
            256, 58
    );

    public GuiForestryBookCategories(IForesterBook book) {
        super(book);
    }

    @Override
    protected void init() {
        super.init();

        int x = 0;
        int y = 0;

        for (IBookCategory category : book.getCategories()) {
            if (category.getEntries().isEmpty()) {
                continue;
            }

            GuiButtonBookCategory button = new GuiButtonBookCategory(
                    y * 3 + x,
                    guiLeft + LEFT_PAGE_START_X + x * 36,
                    guiTop + 25 + y * 36,
                    category
            );

            button.setOnPress(() -> openCategory(category));
            addRenderableWidget(button);

            x++;

            if (x == 3) {
                y++;
                x = 0;
            }
        }
    }

    private void openCategory(IBookCategory category) {
        Minecraft.getInstance().setScreen(
                new GuiForestryBookEntries(book, category)
        );
    }

    @Override
    protected boolean hasButtons() {
        return false;
    }

    @Override
    protected void drawText(GuiGraphics graphics) {
        graphics.drawCenteredString(
                Minecraft.getInstance().font,
                Component.translatable("for.gui.book.about.title")
                        .withStyle(net.minecraft.ChatFormatting.UNDERLINE),
                guiLeft + RIGHT_PAGE_START_X + 52,
                guiTop + PAGE_START_Y,
                0xD3D3D3
        );

        Component about = Component.translatable("for.gui.book.about");
        int textX = guiLeft + RIGHT_PAGE_START_X;
        int textY = guiTop + LEFT_PAGE_START_Y;

        var font = Minecraft.getInstance().font;
        var lines = font.split(about, 108);

        int yOffset = 0;
        for (var line : lines) {
            graphics.drawString(
                    font,
                    line,
                    textX,
                    textY + yOffset,
                    0
            );

            yOffset += font.lineHeight;
        }

        graphics.drawString(
                Minecraft.getInstance().font,
                Component.translatable("for.gui.book.about.author"),
                textX,
                textY + yOffset,
                0
        );

        LOGO.draw(
                graphics,
                textX,
                textY + 110,
                108,
                24
        );
    }

    @Override
    protected Component getBookTitle() {
        return Component.translatable("for.gui.book.categories");
    }
}

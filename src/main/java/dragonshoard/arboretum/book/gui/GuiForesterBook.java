
package dragonshoard.arboretum.book.gui;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.book.IForesterBook;
import dragonshoard.arboretum.book.gui.buttons.GuiButtonBack;
import dragonshoard.arboretum.book.gui.buttons.GuiButtonPage;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiWindow;
import dragonshoard.arboretum.core.gui.IGuiSizable;

import java.util.Collections;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class GuiForesterBook extends GuiWindow implements IGuiSizable {

    public static final ResourceLocation TEXTURE = new ResourceLocation(
            Constants.ASSETS,
            Constants.TEXTURE_PATH_GUI + "/almanac/almanac.png"
    );

    static final int LEFT_PAGE_START_X = 16;
    static final int RIGHT_PAGE_START_X = 132;
    static final int PAGE_START_Y = 12;
    static final int LEFT_PAGE_START_Y = 25;
    static final int RIGHT_PAGE_START_Y = PAGE_START_Y;

    public static final int PAGE_WIDTH = 108;
    public static final int PAGE_HEIGHT = 155;

    private static final int X_SIZE = 256;
    private static final int Y_SIZE = 181;

    @Nullable
    private static GuiForesterBook guiScreen;

    protected final IForesterBook book;

    protected GuiForesterBook(IForesterBook book) {
        super(X_SIZE, Y_SIZE);
        this.book = book;
        setGuiScreen(this);
    }

    public IForesterBook getBook() {
        return book;
    }

    @Override
    protected void init() {
        super.init();

        if (hasButtons()) {
            GuiButtonPage leftButton = addRenderableWidget(
                    new GuiButtonPage(
                            0,
                            guiLeft + 24,
                            guiTop + Y_SIZE - 20,
                            true
                    )
            );

            GuiButtonPage rightButton = addRenderableWidget(
                    new GuiButtonPage(
                            1,
                            guiLeft + X_SIZE - 44,
                            guiTop + Y_SIZE - 20,
                            false
                    )
            );

            GuiButtonBack backButton = addRenderableWidget(
                    new GuiButtonBack(
                            2,
                            guiLeft + X_SIZE / 2 - 12,
                            guiTop + Y_SIZE - 20
                    )
            );

            initButtons(leftButton, rightButton, backButton);
        }
    }

    protected boolean hasButtons() {
        return true;
    }

    protected void initButtons(
            GuiButtonPage leftButton,
            GuiButtonPage rightButton,
            GuiButtonBack backButton) {
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick) {

        graphics.blit(
                TEXTURE,
                guiLeft,
                guiTop,
                0,
                0,
                X_SIZE,
                Y_SIZE
        );

        super.render(graphics, mouseX, mouseY, partialTick);

        Component title = getBookTitle()
                .copy()
                .withStyle(ChatFormatting.UNDERLINE);

        graphics.drawCenteredString(
                Minecraft.getInstance().font,
                title,
                guiLeft + LEFT_PAGE_START_X + 52,
                guiTop + PAGE_START_Y,
                0xD3D3D3
        );

        drawText(graphics);

        drawTooltips(graphics, mouseX, mouseY);
    }

    protected void drawText(GuiGraphics graphics) {
    }

    protected void drawTooltips(
            GuiGraphics graphics,
            int mouseX,
            int mouseY) {

        super.drawTooltips(graphics, mouseX, mouseY);

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null
                || !minecraft.player.containerMenu.getCarried().isEmpty()) {
            return;
        }

        List<String> tooltip = getTooltip(mouseX, mouseY);

        if (!tooltip.isEmpty()) {
        	List<Component> components = tooltip.stream()
        	        .<Component>map(Component::literal)
        	        .toList();

            graphics.renderTooltip(
                    minecraft.font,
                    components,
                    java.util.Optional.empty(),
                    mouseX,
                    mouseY
            );
        }
    }

    protected List<String> getTooltip(int mouseX, int mouseY) {
        return Collections.emptyList();
    }

    protected abstract Component getBookTitle();

    @Nullable
    public static GuiForesterBook getGuiScreen() {
        return guiScreen;
    }

    public static void setGuiScreen(@Nullable GuiForesterBook guiScreen) {
        GuiForesterBook.guiScreen = guiScreen;
    }
}

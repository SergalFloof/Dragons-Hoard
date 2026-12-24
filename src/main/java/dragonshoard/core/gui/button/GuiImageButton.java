package dragonshoard.core.gui.button;

import buildcraft.lib.gui.pos.GuiRectangle;
import buildcraft.lib.gui.pos.IGuiArea;
import dragonshoard.core.gui.BuildCraftGui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
@Deprecated
public class GuiImageButton extends GuiAbstractButton {

    private final int u;
    private final int v;
    private final int baseU;
    private final int baseV;
    private final ResourceLocation texture;

    public GuiImageButton(
        BuildCraftGui gui,
        int id,
        int x,
        int y,
        int size,
        ResourceLocation texture,
        int u,
        int v
    ) {
        this(gui, id, x, y, size, texture, 0, 0, u, v);
    }

    public GuiImageButton(
        BuildCraftGui gui,
        int id,
        int x,
        int y,
        int size,
        ResourceLocation texture,
        int baseU,
        int baseV,
        int u,
        int v
    ) {
        super(gui, String.valueOf(id), new GuiRectangle(x, y, size, size));

        this.u = u;
        this.v = v;
        this.baseU = baseU;
        this.baseV = baseV;
        this.texture = texture;
    }

    public void drawBackground(GuiGraphics graphics, float partialTicks) {
        if (!this.visible) {
            return;
        }

        int x = (int) getX();
        int y = (int) getY();
        int width = (int) getWidth();
        int height = (int) getHeight();

        int buttonState = getButtonState();

        // Button background and state.
        graphics.blit(
            this.texture,
            x,
            y,
            this.baseU + buttonState * width,
            this.baseV,
            width,
            height
        );

        // Button icon.
        graphics.blit(
            this.texture,
            x + 1,
            y + 1,
            this.u,
            this.v,
            width - 2,
            height - 2
        );
    }

    private int getButtonState() {
        if (!this.enabled) {
            return 0;
        }

        if (isMouseOver()) {
            return this.active ? 4 : 2;
        }

        return this.active ? 3 : 1;
    }
}
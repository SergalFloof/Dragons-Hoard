package dragonshoard.forestry.core.gui.buttons;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.gui.Drawable;

@OnlyIn(Dist.CLIENT)
public class GuiToggleButton extends AbstractWidget {
    private final Drawable[] textures = new Drawable[3];

    public GuiToggleButton(
            int buttonId,
            int x,
            int y,
            int widthIn,
            int heightIn,
            Drawable drawable) {
        super(x, y, widthIn, heightIn, Component.empty());

        for (int i = 0; i < textures.length; i++) {
            textures[i] = new Drawable(
                    drawable.textureLocation,
                    drawable.u,
                    drawable.v + drawable.vHeight * i,
                    drawable.uWidth,
                    drawable.vHeight);
        }
    }

    @Override
    protected void renderWidget(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick) {
        int textureState;

        if (!active) {
            textureState = 0;
        } else if (isHoveredOrFocused()) {
            textureState = 2;
        } else {
            textureState = 1;
        }

        textures[textureState].draw(graphics, getX(), getY());
    }

    @Override
    protected void updateWidgetNarration(
            net.minecraft.client.gui.narration.NarrationElementOutput narration) {
        defaultButtonNarrationText(narration);
    }
}

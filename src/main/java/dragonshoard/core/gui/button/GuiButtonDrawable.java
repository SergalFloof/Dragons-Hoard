package dragonshoard.core.gui.button;

import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.ISimpleDrawable;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import net.minecraft.client.gui.GuiGraphics;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuiButtonDrawable extends GuiAbstractButton {

    private final ISimpleDrawable enabledDrawable;
    private final ISimpleDrawable activeDrawable;
    private final ISimpleDrawable hoveredDrawable;
    private final ISimpleDrawable activeHoveredDrawable;
    private final ISimpleDrawable disabledDrawable;
    private final ISimpleDrawable disabledActiveDrawable;

    public GuiButtonDrawable(
            BuildCraftGui gui,
            String id,
            IGuiPosition parent,
            Builder args
    ) {
        super(gui, id, args.rect.offset(parent));

        this.enabledDrawable = args.enabled;
        this.activeDrawable = args.active != null
                ? args.active : this.enabledDrawable;
        this.hoveredDrawable = args.hovered != null
                ? args.hovered : this.enabledDrawable;
        this.activeHoveredDrawable = args.activeHovered != null
                ? args.activeHovered : this.activeDrawable;
        this.disabledDrawable = args.disabled != null
                ? args.disabled : this.enabledDrawable;
        this.disabledActiveDrawable = args.disabledActive != null
                ? args.disabledActive : this.disabledDrawable;
    }

    @Override
    public void drawBackground(GuiGraphics graphics, float partialTicks) {
        if (!this.visible) {
            return;
        }

        ISimpleDrawable drawable;

        if (!this.enabled) {
            drawable = this.active
                    ? this.disabledActiveDrawable
                    : this.disabledDrawable;
        } else if (isMouseOver()) {
            drawable = this.active
                    ? this.activeHoveredDrawable
                    : this.hoveredDrawable;
        } else {
            drawable = this.active
                    ? this.activeDrawable
                    : this.enabledDrawable;
        }

        if (drawable != null) {
            drawable.drawAt(graphics, getX(), getY());
        }
    }

    public static class Builder {

        public final IGuiArea rect;

        public ISimpleDrawable enabled;
        public ISimpleDrawable active;
        public ISimpleDrawable hovered;
        public ISimpleDrawable activeHovered;
        public ISimpleDrawable disabled;
        public ISimpleDrawable disabledActive;

        public Builder(IGuiArea rect, ISimpleDrawable enabled) {
            this.rect = rect;
            this.enabled = enabled;
        }
    }
}
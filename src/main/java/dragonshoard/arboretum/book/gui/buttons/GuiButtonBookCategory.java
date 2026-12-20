package dragonshoard.arboretum.book.gui.buttons;

import dragonshoard.arboretum.api.book.IBookCategory;
import dragonshoard.arboretum.core.gui.GuiUtil;
import dragonshoard.arboretum.core.gui.tooltips.IToolTipProvider;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class GuiButtonBookCategory extends AbstractWidget implements IToolTipProvider {
    public final IBookCategory category;

    private final int buttonId;

    public GuiButtonBookCategory(int buttonId, int x, int y, IBookCategory category) {
        super(x, y, 32, 32, Component.empty());
        this.buttonId = buttonId;
        this.category = category;
    }

    public int getButtonId() {
        return buttonId;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.pose().pushPose();
        graphics.pose().translate(getX(), getY(), 0.0F);
        graphics.pose().scale(2.0F, 2.0F, 1.0F);

        GuiUtil.drawItemStack(graphics, category.getStack(), 0, 0);

        graphics.pose().popPose();
    }

    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        ToolTip toolTip = new ToolTip();
        toolTip.add(category.getLocalizedName());
        return toolTip;
    }

    @Override
    public boolean isToolTipVisible() {
        return true;
    }

    @Override
    public boolean isMouseOver(int mouseX, int mouseY) {
        return mouseX >= getX()
                && mouseY >= getY()
                && mouseX < getX() + width
                && mouseY < getY() + height;
    }

    @Override
    public boolean isRelativeToGui() {
        return false;
    }
    
    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        defaultButtonNarrationText(narrationElementOutput);
    }
    
    private Runnable onPress = () -> {
    };

    public void setOnPress(Runnable onPress) {
        this.onPress = onPress;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        onPress.run();
    }
}
package dragonshoard.arboretum.core.gui.widgets;

import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import dragonshoard.arboretum.core.utils.ItemTooltipUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class ItemStackWidgetBase extends Widget {

    public ItemStackWidgetBase(WidgetManager widgetManager, int xPos, int yPos) {
        super(widgetManager, xPos, yPos);
    }

    protected abstract ItemStack getItemStack();

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        ItemStack itemStack = getItemStack();

        if (!itemStack.isEmpty()) {
            graphics.renderItem(itemStack, xPos + startX, yPos + startY);
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        ItemStack itemStack = getItemStack();
        ToolTip tip = new ToolTip();

        if (!itemStack.isEmpty()) {
            tip.add(ItemTooltipUtil.getInformation(itemStack));
        }

        return tip;
    }
}
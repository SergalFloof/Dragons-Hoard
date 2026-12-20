
package dragonshoard.arboretum.cultivation.gui.widgets;

import javax.annotation.Nullable;
import java.util.Locale;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import dragonshoard.arboretum.core.gui.widgets.ItemStackWidget;
import dragonshoard.arboretum.core.gui.widgets.WidgetManager;
import dragonshoard.arboretum.core.render.ColourProperties;
import dragonshoard.arboretum.cultivation.inventory.InventoryPlanter;
import dragonshoard.core.util.Translator;

public class GhostItemStackWidget extends ItemStackWidget {

    private final Slot slot;

    public GhostItemStackWidget(
            WidgetManager widgetManager,
            int xPos,
            int yPos,
            ItemStack itemStack,
            Slot slot) {

        super(widgetManager, xPos, yPos, itemStack);
        this.slot = slot;
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        if (!slot.hasItem()) {
            super.draw(graphics, startX, startY);
        }

        String directionString = getDirectionString();

        if (!directionString.isEmpty()) {
            graphics.drawString(
                    manager.minecraft.font,
                    directionString,
                    xPos + startX + 5,
                    yPos + startY + 4,
                    ColourProperties.INSTANCE.get("gui.screen"),
                    true
            );
        }

        graphics.setColor(1.0F, 1.0F, 1.0F, 0.5F);

        graphics.blit(
                manager.gui.textureFile,
                xPos + startX,
                yPos + startY,
                206,
                0,
                16,
                16
        );

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private String getDirectionString() {
        if (slot.getSlotIndex() >= InventoryPlanter.SLOT_PRODUCTION_1
                || slot.getSlotIndex() < InventoryPlanter.SLOT_RESOURCES_1
                        + InventoryPlanter.SLOT_RESOURCES_COUNT) {
            return "";
        }

        int index = slot.getSlotIndex() % 4;
        FarmDirection direction = FarmDirection.values()[index];

        String directionString =
                direction.toString().toLowerCase(Locale.ENGLISH);

        return Translator.translateToLocal(
                "for.gui.planter." + directionString
        );
    }

    @Nullable
    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        return null;
    }
}

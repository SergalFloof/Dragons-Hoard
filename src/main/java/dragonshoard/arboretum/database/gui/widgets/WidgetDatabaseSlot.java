
package dragonshoard.arboretum.database.gui.widgets;

import javax.annotation.Nullable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiUtil;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import dragonshoard.arboretum.core.gui.widgets.Widget;
import dragonshoard.arboretum.core.gui.widgets.WidgetManager;
import dragonshoard.arboretum.core.utils.ItemTooltipUtil;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.database.DatabaseItem;
import dragonshoard.arboretum.database.gui.GuiDatabase;
import dragonshoard.arboretum.database.network.packets.PacketExtractItem;
import dragonshoard.arboretum.database.network.packets.PacketInsertItem;
import dragonshoard.core.client.gui.Drawable;

public class WidgetDatabaseSlot extends Widget {

    public static final ResourceLocation TEXTURE_LOCATION =
            new ResourceLocation(
                    Constants.MOD_ID,
                    Constants.TEXTURE_PATH_GUI + "/database_inventory.png"
            );

    public static final Drawable SLOT =
            new Drawable(TEXTURE_LOCATION, 218, 0, 22, 22);

    public static final Drawable SLOT_SELECTED =
            new Drawable(TEXTURE_LOCATION, 218, 22, 22, 22);

    private int xPos;
    private int yPos;
    private boolean isEmpty;
    private int databaseIndex;
    private boolean ignoreMouseUp;
    private boolean mouseOver;

    public WidgetDatabaseSlot(WidgetManager manager) {
        super(manager, 0, 0);
        this.databaseIndex = -1;
        this.isEmpty = false;
    }

    public void update(
            int xPos,
            int yPos,
            int databaseIndex,
            boolean isEmpty) {

        this.xPos = xPos;
        this.yPos = yPos;
        this.databaseIndex = databaseIndex;
        this.isEmpty = isEmpty;
    }

    public int getDatabaseIndex() {
        return databaseIndex;
    }

    @Override
    public boolean isMouseOver(int mouseX, int mouseY) {
        return mouseX >= xPos
                && mouseX <= xPos + width
                && mouseY >= yPos
                && mouseY <= yPos + height;
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        Drawable texture = isSelected() ? SLOT_SELECTED : SLOT;

        texture.draw(graphics, startX + xPos - 3, startY + yPos - 3);

        ItemStack itemStack = getItemStack();

        if (!itemStack.isEmpty()) {
            GuiUtil.drawItemStack(
                    graphics,
                    itemStack,
                    startX + xPos,
                    startY + yPos
            );
        }

        if (mouseOver) {
            drawMouseOver(graphics, startX, startY);
        }
    }

    private void drawMouseOver(
            GuiGraphics graphics,
            int startX,
            int startY) {

        graphics.fill(
                RenderType.guiOverlay(),
                startX + xPos,
                startY + yPos,
                startX + xPos + width,
                startY + yPos + height,
                0x80FFFFFF
        );
    }

    @Override
    public void update(int mouseX, int mouseY) {
        mouseOver = isMouseOver(mouseX, mouseY);
    }

    @Override
    public void handleMouseClick(
            int mouseX,
            int mouseY,
            int mouseButton) {

        if ((mouseButton != 0 && mouseButton != 1 && mouseButton != 2)
                || !manager.minecraft.player.containerMenu.getCarried().isEmpty()) {
            return;
        }

        GuiDatabase gui = (GuiDatabase) manager.gui;
        DatabaseItem item = gui.getItem(databaseIndex);

        if (item == null) {
            return;
        }

        if (Screen.hasControlDown() && mouseButton == 0) {
            gui.analyzer.setSelectedSlot(databaseIndex);
            return;
        }

        ignoreMouseUp = true;

        byte flags = 0;

        if (Screen.hasShiftDown()) {
            flags |= PacketExtractItem.SHIFT;
        }

        if (mouseButton == 1) {
            flags |= PacketExtractItem.HALF;
        } else if (mouseButton == 2
                && manager.minecraft.player.getAbilities().instabuild) {
            flags |= PacketExtractItem.CLONE;
        }

        NetworkUtil.sendToServer(
                new PacketExtractItem(item.invIndex, flags)
        );
    }

    @Override
    public boolean handleMouseRelease(
            int mouseX,
            int mouseY,
            int eventType) {

        if (!isMouseOver(mouseX, mouseY)
                || ignoreMouseUp
                || (eventType != 0 && eventType != 1)
                || !manager.minecraft.player.containerMenu.getCarried().isEmpty()) {

            ignoreMouseUp = false;
            return false;
        }

        GuiDatabase gui = (GuiDatabase) manager.gui;
        DatabaseItem item = gui.getItem(databaseIndex);

        if (item == null) {
            return false;
        }

        NetworkUtil.sendToServer(
                new PacketInsertItem(eventType == 1)
        );

        return true;
    }

    @Nullable
    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        ItemStack itemStack = getItemStack();
        ToolTip tip = new ToolTip();

        if (!itemStack.isEmpty()) {
            tip.add(ItemTooltipUtil.getInformation(itemStack));
        }

        return tip;
    }

    public boolean isSelected() {
        if (!isEmpty) {
            return false;
        }

        DatabaseItem slotItem =
                ((GuiDatabase) manager.gui).getItem(databaseIndex);

        DatabaseItem selectedItem =
                ((GuiDatabase) manager.gui).getSelectedItem();

        return slotItem != null && slotItem.equals(selectedItem);
    }

    public ItemStack getItemStack() {
        if (!isEmpty) {
            return ItemStack.EMPTY;
        }

        DatabaseItem item =
                ((GuiDatabase) manager.gui).getItem(databaseIndex);

        if (item == null) {
            return ItemStack.EMPTY;
        }

        return item.itemStack;
    }
}

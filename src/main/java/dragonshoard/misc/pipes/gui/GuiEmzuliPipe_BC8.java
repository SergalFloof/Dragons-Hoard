
package dragonshoard.misc.pipes.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.DyeColor;

import dragonshoard.misc.pipes.container.ContainerEmzuliPipe_BC8;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourEmzuli.SlotIndex;

public class GuiEmzuliPipe_BC8
        extends AbstractContainerScreen<ContainerEmzuliPipe_BC8> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(
                    "buildcrafttransport",
                    "textures/gui/pipe_emzuli.png"
            );

    private static final int SIZE_X = 176;
    private static final int SIZE_Y = 166;

    private static final int[][] BUTTON_POSITIONS = {
            {49, 19},
            {49, 47},
            {106, 19},
            {106, 47}
    };

    public GuiEmzuliPipe_BC8(
            ContainerEmzuliPipe_BC8 menu,
            Inventory inventory,
            Component title
    ) {
        super(menu, inventory, title);

        imageWidth = SIZE_X;
        imageHeight = SIZE_Y;
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        graphics.blit(
                TEXTURE,
                leftPos,
                topPos,
                0,
                0,
                SIZE_X,
                SIZE_Y
        );

        renderPaintButtons(graphics);
        renderActiveSlots(graphics);
    }

    private void renderPaintButtons(GuiGraphics graphics) {
        for (SlotIndex index : SlotIndex.VALUES) {
            int[] position = BUTTON_POSITIONS[index.ordinal()];
            int x = leftPos + position[0];
            int y = topPos + position[1];

            DyeColor colour = menu.behaviour.slotColours.get(index);

            // Button background.
            graphics.blit(
                    TEXTURE,
                    x,
                    y,
                    176,
                    0,
                    20,
                    20
            );

            // Paintbrush colour indicator.
            if (colour == null) {
                graphics.blit(
                        TEXTURE,
                        x + 2,
                        y + 2,
                        176,
                        40,
                        16,
                        16
                );
            } else {
            	int rgb = colour.getFireworkColor();

                graphics.fill(
                        x + 5,
                        y + 5,
                        x + 15,
                        y + 15,
                        0xFF000000 | rgb
                );

                graphics.fill(
                        x + 6,
                        y + 6,
                        x + 14,
                        y + 14,
                        0xFF000000 | rgb
                );
            }
        }
    }

    private void renderActiveSlots(GuiGraphics graphics) {
        SlotIndex currentSlot = menu.behaviour.getCurrentSlot();

        for (SlotIndex index : menu.behaviour.getActiveSlots()) {
            boolean current = index == currentSlot;

            int x = index.ordinal() < 2 ? 4 : 155;
            int y = index.ordinal() % 2 == 0 ? 21 : 49;

            int colour = current
                    ? 0xFF40D040
                    : 0xFF808080;

            graphics.fill(
                    leftPos + x,
                    topPos + y,
                    leftPos + x + 16,
                    topPos + y + 16,
                    colour
            );

            graphics.fill(
                    leftPos + x + 2,
                    topPos + y + 2,
                    leftPos + x + 14,
                    topPos + y + 14,
                    0xFF202020
            );
        }
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        Component title = Component.translatable(
                "gui.pipes.emzuli.title"
        );

        graphics.drawString(
                font,
                title,
                (imageWidth - font.width(title)) / 2,
                6,
                0x404040,
                false
        );

        graphics.drawString(
                font,
                Component.translatable("gui.inventory"),
                8,
                imageHeight - 93,
                0x404040,
                false
        );
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (button >= 0 && button <= 2) {
            for (SlotIndex index : SlotIndex.VALUES) {
                int[] position = BUTTON_POSITIONS[index.ordinal()];

                int x = leftPos + position[0];
                int y = topPos + position[1];

                if (mouseX >= x && mouseX < x + 20
                        && mouseY >= y && mouseY < y + 20) {

                    DyeColor oldColour =
                            menu.behaviour.slotColours.get(index);

                    DyeColor newColour;

                    if (button == 2) {
                        newColour = null;
                    } else {
                        int direction = button == 0 ? 1 : -1;

                        if (oldColour == null) {
                            newColour = direction > 0
                                    ? DyeColor.WHITE
                                    : DyeColor.BLACK;
                        } else {
                            int next = Math.floorMod(
                                    oldColour.getId() + direction,
                                    DyeColor.values().length
                            );

                            newColour = DyeColor.byId(next);
                        }
                    }

                    menu.paintWidgets.get(index).setColour(newColour);

                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}

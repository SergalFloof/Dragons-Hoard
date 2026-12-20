
package dragonshoard.arboretum.core.machines.storage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class GuiCompartment extends AbstractContainerScreen<ContainerCompartment> {

    private final List<Button> tabButtons = new ArrayList<>();

    private EditBox tabName;

    public GuiCompartment(
            ContainerCompartment menu,
            Inventory inventory,
            Component title
    ) {
        super(menu, inventory, title);

        this.imageWidth =
                ContainerCompartment.getScreenWidth(menu.getInventory());

        this.imageHeight = ContainerCompartment.GUI_HEIGHT;

        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    @Override
    protected void init() {
        super.init();

        tabButtons.clear();

        int tabCount = menu.getTabCount();
        int buttonWidth = Math.min(40, (imageWidth - 16) / tabCount);
        int startX = leftPos + (imageWidth - tabCount * buttonWidth) / 2;

        for (int i = 0; i < tabCount; i++) {
            final int tab = i;

            Button button = Button.builder(
                    Component.empty(),
                    ignored -> {
                        menu.selectTab(tab);
                        updateTabName();
                    }
            ).bounds(
                    startX + i * buttonWidth,
                    topPos + 17,
                    buttonWidth,
                    20
            ).build();

            tabButtons.add(button);
            addRenderableWidget(button);
        }

        tabName = new EditBox(
                font,
                leftPos + 6,
                topPos + 137,
                82,
                16,
                Component.translatable("dragonshoard.arboretum.gui.compartment.tab_name")
        );

        tabName.setMaxLength(32);
        tabName.setValue(menu.getCurrentTab().getName());

        addRenderableWidget(tabName);

        addRenderableWidget(Button.builder(
                Component.translatable("dragonshoard.arboretum.gui.compartment.apply"),
                button -> menu.renameSelectedTab(tabName.getValue())
        ).bounds(
                leftPos + 92,
                topPos + 137,
                42,
                16
        ).build());

        addRenderableWidget(Button.builder(
                Component.translatable("dragonshoard.arboretum.gui.compartment.icon"),
                button -> menu.setSelectedTabIcon()
        ).bounds(
                leftPos + 138,
                topPos + 137,
                42,
                16
        ).build());

        addRenderableWidget(Button.builder(
                Component.translatable("dragonshoard.arboretum.gui.compartment.color"),
                button -> menu.cycleSelectedTabColor()
        ).bounds(
                leftPos + 184,
                topPos + 137,
                58,
                16
        ).build());
    }

    private void updateTabName() {
        if (tabName != null) {
            tabName.setValue(menu.getCurrentTab().getName());
        }
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        // Main background.
        graphics.fill(
                leftPos,
                topPos,
                leftPos + imageWidth,
                topPos + imageHeight,
                0xFF444444
        );

        graphics.fill(
                leftPos + 2,
                topPos + 2,
                leftPos + imageWidth - 2,
                topPos + imageHeight - 2,
                0xFFC6C6C6
        );

        // Inventory and compartment panels.
        graphics.fill(
                leftPos + 4,
                topPos + 39,
                leftPos + imageWidth - 4,
                topPos + 134,
                0xFF777777
        );

        graphics.fill(
                leftPos + 4,
                topPos + 157,
                leftPos + imageWidth - 4,
                topPos + 218,
                0xFF777777
        );

        // Slot backgrounds.
        for (Slot slot : menu.slots) {
            int x = leftPos + slot.x;
            int y = topPos + slot.y;

            graphics.fill(
                    x,
                    y,
                    x + 18,
                    y + 18,
                    0xFF555555
            );

            graphics.fill(
                    x + 1,
                    y + 1,
                    x + 17,
                    y + 17,
                    0xFF8B8B8B
            );
        }
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        graphics.drawString(
                font,
                title,
                (imageWidth - font.width(title)) / 2,
                5,
                0x404040,
                false
        );

        graphics.drawString(
                font,
                Component.translatable("dragonshoard.arboretum.gui.compartment.inventory"),
                8,
                148,
                0x404040,
                false
        );
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        super.render(graphics, mouseX, mouseY, partialTick);

        // Display each tab's selected icon.
        for (int i = 0; i < tabButtons.size(); i++) {
            Button button = tabButtons.get(i);

            graphics.renderItem(
                    menu.getTab(i).getIcon(),
                    button.getX() + (button.getWidth() - 16) / 2,
                    button.getY() + 2
            );
        }

        // Outline the selected tab using its configured color.
        Button selected = tabButtons.get(menu.getSelectedTab());

        int color = menu.getCurrentTab().getColor().getColor()
                | 0xFF000000;

        int x = selected.getX();
        int y = selected.getY();
        int width = selected.getWidth();
        int height = selected.getHeight();

        graphics.fill(x, y, x + width, y + 2, color);
        graphics.fill(x, y + height - 2, x + width, y + height, color);
        graphics.fill(x, y, x + 2, y + height, color);
        graphics.fill(x + width - 2, y, x + width, y + height, color);

        renderTooltip(graphics, mouseX, mouseY);
    }
}

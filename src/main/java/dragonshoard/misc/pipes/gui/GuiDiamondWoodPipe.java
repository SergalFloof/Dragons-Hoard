package dragonshoard.misc.pipes.gui;


import dragonshoard.api.pipes.core.IFlowItems;
import dragonshoard.misc.pipes.container.ContainerDiamondWoodPipe;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourWoodDiamond;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourWoodDiamond.FilterMode;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiDiamondWoodPipe
        extends AbstractContainerScreen<ContainerDiamondWoodPipe> {

    private final PipeBehaviourWoodDiamond pipe;

    private Button whiteListButton;
    private Button blackListButton;
    private Button roundRobinButton;

    private final boolean supportsRoundRobin;

    public GuiDiamondWoodPipe(
            ContainerDiamondWoodPipe menu,
            Inventory playerInventory,
            Component title
    ) {
        super(menu, playerInventory, title);

        this.pipe = menu.behaviour;
        this.supportsRoundRobin =
                pipe.pipe.getFlow() instanceof IFlowItems;

        this.imageWidth = 175;
        this.imageHeight = 161;
        this.inventoryLabelY = 68;
    }

    @Override
    protected void init() {
        super.init();

        whiteListButton = addRenderableWidget(Button.builder(
                Component.literal("W"),
                button -> setFilterMode(FilterMode.WHITE_LIST)
        ).bounds(leftPos + 7, topPos + 41, 18, 18).build());

        blackListButton = addRenderableWidget(Button.builder(
                Component.literal("B"),
                button -> setFilterMode(FilterMode.BLACK_LIST)
        ).bounds(leftPos + 25, topPos + 41, 18, 18).build());

        if (supportsRoundRobin) {
            roundRobinButton = addRenderableWidget(Button.builder(
                    Component.literal("R"),
                    button -> setFilterMode(FilterMode.ROUND_ROBIN)
            ).bounds(leftPos + 43, topPos + 41, 18, 18).build());
        }
    }

    private void setFilterMode(FilterMode mode) {
        menu.sendNewFilterMode(mode);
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

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        int x = leftPos;
        int y = topPos;

        graphics.fill(
                x, y,
                x + imageWidth,
                y + imageHeight,
                0xFFC6C6C6
        );

        graphics.fill(x, y, x + imageWidth, y + 1, 0xFF404040);
        graphics.fill(x, y, x + 1, y + imageHeight, 0xFF404040);
        graphics.fill(
                x + imageWidth - 1, y,
                x + imageWidth, y + imageHeight,
                0xFFFFFFFF
        );
        graphics.fill(
                x, y + imageHeight - 1,
                x + imageWidth, y + imageHeight,
                0xFFFFFFFF
        );

        // Filter slots
        for (int i = 0; i < 9; i++) {
            int slotX = x + 8 + i * 18;
            int slotY = y + 18;

            graphics.fill(
                    slotX - 1,
                    slotY - 1,
                    slotX + 17,
                    slotY + 17,
                    0xFF373737
            );

            graphics.fill(
                    slotX,
                    slotY,
                    slotX + 16,
                    slotY + 16,
                    0xFF8B8B8B
            );
        }

        // Round-robin indicator
        if (pipe.filterMode == FilterMode.ROUND_ROBIN) {
            int indicatorX = pipe.filterValid
                    ? x + 6 + 18 * pipe.currentFilter
                    : x + 6;

            graphics.fill(
                    indicatorX,
                    y + 16,
                    indicatorX + 18,
                    y + 17,
                    0xFFFFFF00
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
                Component.translatable("gui.pipes.emerald.title"),
                (imageWidth - font.width(
                        Component.translatable("gui.pipes.emerald.title")
                )) / 2,
                6,
                0x404040,
                false
        );

        graphics.drawString(
                font,
                Component.translatable("container.inventory"),
                8,
                inventoryLabelY,
                0x404040,
                false
        );

        String mode = switch (pipe.filterMode) {
            case WHITE_LIST -> "Whitelist";
            case BLACK_LIST -> "Blacklist";
            case ROUND_ROBIN -> "Round Robin";
        };

        graphics.drawString(
                font,
                mode,
                68,
                45,
                0x404040,
                false
        );
    }
}
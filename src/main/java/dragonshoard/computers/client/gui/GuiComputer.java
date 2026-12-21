package dragonshoard.computers.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;

import dragonshoard.computers.client.gui.widgets.WidgetTerminal;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.computer.core.IComputer;
import dragonshoard.computers.shared.computer.core.IContainerComputer;
import dragonshoard.computers.shared.computer.inventory.ContainerComputer;
import dragonshoard.computers.shared.util.InputDebugLog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class GuiComputer<T extends AbstractContainerMenu>
extends AbstractContainerScreen<T>
{
    private static final ResourceLocation BACKGROUND =
        new ResourceLocation("dragons_computers", "textures/gui/corners.png");

    private static final ResourceLocation BACKGROUND_ADVANCED =
        new ResourceLocation("dragons_computers", "textures/gui/corners_advanced.png");

    private static final ResourceLocation BACKGROUND_COMMAND =
        new ResourceLocation("dragons_computers", "textures/gui/corners_command.png");

    private final ComputerFamily family;
    private final IComputer computer;
    private final int termWidth;
    private final int termHeight;

    private WidgetTerminal terminal;

    public GuiComputer(
    	    T menu,
    	    Inventory playerInventory,
    	    ComputerFamily family,
    	    IComputer computer,
    	    int termWidth,
    	    int termHeight
    	)
    	{
    	    super(menu, playerInventory, Component.empty());

    	    this.family = family;
    	    this.computer = computer;
    	    this.termWidth = termWidth;
    	    this.termHeight = termHeight;

    	    this.terminal = null;
    	}

    @Override
    protected void init()
    {
        super.init();

        terminal = new WidgetTerminal(
            0,
            0,
            termWidth,
            termHeight,
            () -> menu instanceof IContainerComputer computerMenu
                ? computerMenu.getComputer()
                : computer,
            2,
            2,
            2,
            2
        );

        terminal.setAllowFocusLoss(false);
        InputDebugLog.log("GUI initialized; computer=" + (computer != null)
            + ", terminal=" + (terminal != null));

        imageWidth = terminal.getWidth() + 24;
        imageHeight = terminal.getHeight() + 24;
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();

        if (terminal != null)
        {
            terminal.update();
            terminal.handleKeyboardInput();
        }
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (keyCode == 256)
        {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        InputDebugLog.log("GUI keyPressed keyCode=" + keyCode
            + ", terminal=" + (terminal != null));

        if (terminal != null)
        {
            terminal.keyPressed(keyCode, modifiers);
            terminal.keyTyped((char) 0, keyCode);
        }

        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers)
    {
        if (terminal != null)
        {
            terminal.keyReleased(keyCode);
        }

        return keyCode == 256
            ? super.keyReleased(keyCode, scanCode, modifiers)
            : true;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers)
    {
        InputDebugLog.log("GUI charTyped codePoint=" + (int) codePoint
            + ", terminal=" + (terminal != null));

        if (terminal != null)
        {
            terminal.keyTyped(codePoint, 0);
            return true;
        }

        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta)
    {
        if (terminal != null)
        {
            int startX = (width - terminal.getWidth()) / 2;
            int startY = (height - terminal.getHeight()) / 2;

            if (mouseX >= startX
                && mouseX < startX + terminal.getWidth()
                && mouseY >= startY
                && mouseY < startY + terminal.getHeight())
            {
                terminal.mouseScrolled(
                    mouseX - startX,
                    mouseY - startY,
                    delta
                );
                return true;
            }
        }

        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        if (terminal != null)
        {
            int startX = (width - terminal.getWidth()) / 2;
            int startY = (height - terminal.getHeight()) / 2;

            terminal.mouseClicked(
                (int) mouseX - startX,
                (int) mouseY - startY,
                button
            );
        }

        return true;
    }

    @Override
    protected void renderBg(
        GuiGraphics guiGraphics,
        float partialTick,
        int mouseX,
        int mouseY
    )
    {
        // The computer screen draws its own background and border.
    }

    @Override
    protected void renderLabels(
        GuiGraphics guiGraphics,
        int mouseX,
        int mouseY
    )
    {
        // No inventory labels are displayed.
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick)
    {
        renderBackground(guiGraphics);

        if (terminal != null)
        {
            int startX = (width - terminal.getWidth()) / 2;
            int startY = (height - terminal.getHeight()) / 2;

            int endX = startX + terminal.getWidth();
            int endY = startY + terminal.getHeight();

            terminal.draw(
            	    Minecraft.getInstance(),
            	    guiGraphics,
            	    startX,
            	    startY,
            	    mouseX,
            	    mouseY
            	
            );

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            ResourceLocation background;

            switch (family)
            {
                case Advanced:
                    background = BACKGROUND_ADVANCED;
                    break;

                case Command:
                    background = BACKGROUND_COMMAND;
                    break;

                case Normal:
                default:
                    background = BACKGROUND;
                    break;
            }

            RenderSystem.setShaderTexture(0, background);

            
            guiGraphics.blit(background, startX - 12, startY - 12, 12, 28, 12, 12);
            guiGraphics.blit(background, startX - 12, endY, 12, 40, 12, 16);
            guiGraphics.blit(background, endX, startY - 12, 24, 28, 12, 12);
            guiGraphics.blit(background, endX, endY, 24, 40, 12, 16);

            guiGraphics.blit(background, startX, startY - 12, 0, 0, endX - startX, 12);
            guiGraphics.blit(background, startX, endY, 0, 12, endX - startX, 16);

            guiGraphics.blit(background, startX - 12, startY, 0, 28, 12, endY - startY);
            guiGraphics.blit(background, endX, startY, 36, 28, 12, endY - startY);
           
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}
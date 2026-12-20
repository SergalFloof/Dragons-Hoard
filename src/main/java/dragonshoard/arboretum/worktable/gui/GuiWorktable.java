package dragonshoard.arboretum.worktable.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.buttons.GuiBetterButton;
import dragonshoard.arboretum.core.gui.buttons.StandardButtonTextureSets;
import dragonshoard.arboretum.worktable.gui.widgets.ClearWorktable;
import dragonshoard.arboretum.worktable.gui.widgets.MemorizedRecipeSlot;
import dragonshoard.arboretum.worktable.recipes.RecipeMemory;
import dragonshoard.arboretum.worktable.tiles.TileWorktable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiWorktable extends GuiForestryTitled<ContainerWorktable> {
    private static final int SPACING = 18;

    private final TileWorktable tile;
    private boolean hasRecipeConflict;

    public GuiWorktable(ContainerWorktable menu, Inventory inventory, Component title) {
        this(menu, inventory, title, menu.getTile());
    }

    public GuiWorktable(ContainerWorktable menu, Inventory inventory, Component title, TileWorktable tile) {
    	super(Constants.TEXTURE_PATH_GUI + "/worktable2.png", menu, inventory, title, tile);
        this.tile = tile;

        this.imageHeight = 218;

        RecipeMemory recipeMemory = tile.getMemory();

        int slot = 0;
        for (int y = 0; y < 3; y++) {
            int yPos = 20 + y * SPACING;
            for (int x = 0; x < 3; x++) {
                int xPos = 110 + x * SPACING;
                MemorizedRecipeSlot memorizedRecipeSlot =
                    new MemorizedRecipeSlot(widgetManager, xPos, yPos, recipeMemory, slot++);
                widgetManager.add(memorizedRecipeSlot);
            }
        }

        widgetManager.add(new ClearWorktable(widgetManager, 66, 19));
    }

    @Override
    public void containerTick() {
        super.containerTick();

        boolean recipeConflict = tile.hasRecipeConflict();
        if (hasRecipeConflict != recipeConflict) {
            hasRecipeConflict = recipeConflict;
            if (hasRecipeConflict) {
                addButtons();
            } else {
                clearConflictButtons();
            }
        }
    }

    private void addButtons() {
        addRenderableWidget(new GuiBetterButton(
            0, leftPos + 76, topPos + 56, StandardButtonTextureSets.LEFT_BUTTON_SMALL
        ));
        addRenderableWidget(new GuiBetterButton(
            1, leftPos + 85, topPos + 56, StandardButtonTextureSets.RIGHT_BUTTON_SMALL
        ));
    }

    private void clearConflictButtons() {
        // Remove only the conflict-selection buttons, leaving other screen widgets intact.
        children().removeIf(child -> child instanceof GuiBetterButton);
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addHintLedger("worktable");
    }
}
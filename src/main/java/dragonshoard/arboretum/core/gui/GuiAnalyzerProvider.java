package dragonshoard.arboretum.core.gui;

import javax.annotation.Nullable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import dragonshoard.arboretum.api.genetics.IGeneticAnalyzer;
import dragonshoard.arboretum.api.genetics.IGeneticAnalyzerProvider;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.core.gui.buttons.GuiToggleButton;
import dragonshoard.arboretum.core.gui.elements.GeneticAnalyzer;
import dragonshoard.arboretum.core.gui.elements.GuiElementFactory;
import dragonshoard.arboretum.core.gui.slots.SlotAnalyzer;
import dragonshoard.arboretum.core.tiles.ITitled;
import dragonshoard.core.client.gui.Drawable;
import dragonshoard.core.inventory.watchers.ISlotChangeWatcher;

public abstract class GuiAnalyzerProvider<C extends AbstractContainerMenu>
        extends GuiForestryTitled<C>
        implements IGeneticAnalyzerProvider, ISlotChangeWatcher {

    protected static final Drawable SELECTED_COMB_SLOT =
            new Drawable(GeneticAnalyzer.TEXTURE, 163, 0, 22, 22);

    protected static final Drawable TOGGLE_BUTTON =
            new Drawable(GeneticAnalyzer.TEXTURE, 35, 166, 18, 20);

    private static boolean analyzerVisible;

    public final IGeneticAnalyzer analyzer;

    @Nullable
    private final SlotAnalyzer slotAnalyzer;

    private final int buttonX;
    private final int buttonY;
    private final int screenDistance;
    private final int slots;
    private final int firstSlot;

    private boolean dirtyAnalyzer;
    private boolean dirty = true;

    protected GuiAnalyzerProvider(
            String texture,
            C container,
            Inventory inventory,
            Component title,
            ITitled titled,
            int buttonX,
            int buttonY,
            int slots,
            int firstSlot
    ) {
        this(
                texture, container, inventory, title, titled,
                buttonX, buttonY, 0, false, slots, firstSlot
        );
    }

    protected GuiAnalyzerProvider(
            String texture,
            C container,
            Inventory inventory,
            Component title,
            ITitled titled,
            int buttonX,
            int buttonY,
            int screenDistance,
            boolean hasBorder,
            int slots,
            int firstSlot
    ) {
        super(texture, container, inventory, title, titled);

        this.buttonX = buttonX;
        this.buttonY = buttonY;
        this.screenDistance = screenDistance;
        this.slots = slots;
        this.firstSlot = firstSlot;

        this.analyzer = GuiElementFactory.INSTANCE.createAnalyzer(
                window,
                -189 - screenDistance,
                0,
                hasBorder,
                this
        );

        SlotAnalyzer foundSlot = null;

        if (container instanceof IContainerAnalyzerProvider provider) {
            Slot slot = provider.getAnalyzerSlot();

            if (slot instanceof SlotAnalyzer analyzerSlot) {
                analyzerSlot.setGui(this);
                foundSlot = analyzerSlot;
            }
        }

        this.slotAnalyzer = foundSlot;
        updateVisibility();
    }

    private void updateVisibility() {
        // The analyzer panel is available only when a Portable Analyzer
        // was found in the player's inventory.
        analyzer.setVisible(slotAnalyzer != null && analyzerVisible);
    }

    protected abstract void drawSelectedSlot(GuiGraphics graphics, int selectedSlot);

    @Override
    protected void init() {
        super.init();

        if (analyzer.isVisible()) {
            leftPos = (width - imageWidth + analyzer.getWidth()
                    + screenDistance) / 2;
        }

        window.init(leftPos, topPos + (imageHeight - 166) / 2);

        GuiToggleButton toggleButton = new GuiToggleButton(
                0,
                leftPos + buttonX,
                topPos + buttonY,
                18,
                20,
                TOGGLE_BUTTON
        ) {
            @Override
            public void onClick(double mouseX, double mouseY) {
                super.onClick(mouseX, mouseY);
                setAnalyzerVisible(!isAnalyzerVisible());
                updateVisibility();
                dirtyAnalyzer = true;
            }
        };

        toggleButton.active = slotAnalyzer != null;
        addRenderableWidget(toggleButton);

        dirty = true;

        if (slotAnalyzer != null) {
            IGuiElement element = analyzer.getItemElement();

            slotAnalyzer.setPosition(
                    element.getAbsoluteX() - leftPos + 6,
                    element.getAbsoluteY() - topPos + 9
            );
        }
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        if (dirtyAnalyzer) {
            dirtyAnalyzer = false;
            clearWidgets();
            init();
        }

        if (dirty) {
            analyzer.update();
            dirty = false;
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);

        if (analyzer.isVisible()) {
            int selectedSlot = analyzer.getSelected();

            if (selectedSlot >= 0) {
                drawSelectedSlot(graphics, selectedSlot);
            }
        }
    }

    @Override
    public void onSlotChanged(
            net.minecraft.world.Container inventory,
            int slot
    ) {
        if (slot == analyzer.getSelected()) {
            dirty = true;
        }
    }

    @Override
    public int getSelectedSlot(int index) {
        // Slot zero contains the analyzer's energy.
        return 1 + index;
    }

    @Override
    public int getSlotCount() {
        return slots;
    }

    @Override
    public int getFirstSlot() {
        return firstSlot;
    }

    private static void setAnalyzerVisible(boolean visible) {
        analyzerVisible = visible;
    }

    private static boolean isAnalyzerVisible() {
        return analyzerVisible;
    }
}

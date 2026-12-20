
package dragonshoard.arboretum.core.gui.elements;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IDatabasePlugin;
import dragonshoard.arboretum.api.genetics.IDatabaseTab;
import dragonshoard.arboretum.api.genetics.IGeneticAnalyzer;
import dragonshoard.arboretum.api.genetics.IGeneticAnalyzerProvider;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.IWindowElement;
import dragonshoard.arboretum.api.gui.events.GuiEvent;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.buttons.StandardButtonTextureSets;
import dragonshoard.arboretum.core.gui.elements.layouts.ElementGroup;
import dragonshoard.arboretum.core.gui.widgets.IScrollable;
import dragonshoard.arboretum.core.network.packets.PacketGuiSelectRequest;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.client.gui.Drawable;
import dragonshoard.core.util.Translator;

@OnlyIn(Dist.CLIENT)
public class GeneticAnalyzer extends ElementGroup implements IGeneticAnalyzer, IScrollable {
	public static final ResourceLocation TEXTURE =
	        new ResourceLocation(
	                Constants.MOD_ID,
	                Constants.TEXTURE_PATH_GUI + "/analyzer_screen.png");

    public static final Drawable SCROLLBAR_BACKGROUND =
            new Drawable(TEXTURE, 202, 0, 3, 142);
    public static final Drawable SCROLLBAR_SLIDER =
            new Drawable(TEXTURE, 205, 0, 3, 5);
    public static final Drawable SELECTION_BAR =
            new Drawable(TEXTURE, 70, 166, 107, 32);
    public static final Drawable ANALYZER_BUTTON =
            new Drawable(TEXTURE, 163, 40, 22, 25);

    private final IGeneticAnalyzerProvider provider;

    private final ScrollBarElement scrollBar;
    private final ScrollableElement scrollable;
    private final DatabaseElement scrollableContent;
    private final GeneticAnalyzerTabs tabs;
    private final IGuiElement itemElement;
    private final ButtonElement leftButton;
    private final ButtonElement rightButton;
    private final ButtonElement analyzeButton;

    private int selectedSlot = -1;

    public GeneticAnalyzer(
            IWindowElement window,
            int xPos,
            int yPos,
            boolean rightBoarder,
            IGeneticAnalyzerProvider provider) {
        super(
                xPos - (rightBoarder ? 6 : 0),
                yPos,
                189 + (rightBoarder ? 6 : 0),
                194);

        window.add(this);
        this.provider = provider;

        // Background texture
        drawable(
                32,
                0,
                new Drawable(
                        TEXTURE,
                        0,
                        0,
                        163 + (rightBoarder ? 0 : -6),
                        166));

        // Text area
        scrollable = new ScrollableElement(32 + 10, 8, 145, 150);
        add(scrollable);

        scrollableContent = new DatabaseElement(145);
        scrollable.setContent(scrollableContent);
        scrollable.add(scrollableContent);

        // Scrollbar
        scrollBar = new ScrollBarElement(
                width - 10 - (rightBoarder ? 6 : 0),
                12,
                SCROLLBAR_BACKGROUND,
                false,
                SCROLLBAR_SLIDER);
        scrollBar.hide();
        add(scrollBar);

        // Side tabs
        tabs = new GeneticAnalyzerTabs(0, 5, this);
        add(tabs);

        // Selection bar
        itemElement = drawable(
                (getWidth() + 32 - SELECTION_BAR.uWidth) / 2,
                162,
                SELECTION_BAR);

        leftButton = add(new ButtonElement(
                itemElement.getX() + 30,
                itemElement.getY() + 9,
                StandardButtonTextureSets.LEFT_BUTTON,
                button -> subtract()));

        rightButton = add(new ButtonElement(
                itemElement.getX() + 64,
                itemElement.getY() + 9,
                StandardButtonTextureSets.RIGHT_BUTTON,
                button -> add()));

        analyzeButton = add(new ButtonElement(
                itemElement.getX() + 80,
                itemElement.getY() + 2,
                ANALYZER_BUTTON,
                button -> NetworkUtil.sendToServer(
                        new PacketGuiSelectRequest(
                                0,
                                provider.getSelectedSlot(selectedSlot)))));

        add(new AbstractItemElement(
                itemElement.getX() + 44,
                itemElement.getY() + 9) {
            @Override
            protected ItemStack getStack() {
                return provider.getSpecimen(selectedSlot);
            }
        });

        addEventHandler(GuiEvent.KeyEvent.class, event -> {
            int keyCode = event.getKey();

            if ((keyCode == 264 || keyCode == 262) && rightButton.isEnabled()) {
                rightButton.onPressed();
            } else if ((keyCode == 265 || keyCode == 263) && leftButton.isEnabled()) {
                leftButton.onPressed();
            } else if (keyCode == 257 && analyzeButton.isEnabled()) {
                analyzeButton.onPressed();
            }
        });
    }

    @Override
    public void init() {
        leftButton.setEnabled(canSubtract());
        rightButton.setEnabled(canAdd());
        updateSelected();
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    @Override
    public IGeneticAnalyzerProvider getProvider() {
        return provider;
    }

    public IGuiElement getItemElement() {
        return itemElement;
    }

    @Override
    public void update() {
        if (!isVisible()) {
            return;
        }

        ItemStack stack = provider.getSpecimen(selectedSlot);
        ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(stack);

        if (root != null) {
            IDatabasePlugin databasePlugin = root.getSpeciesPlugin();

            if (databasePlugin != null) {
                IIndividual individual = root.getMember(stack);

                if (individual != null) {
                    if (individual.isAnalyzed()) {
                        tabs.setPlugin(databasePlugin);
                        IDatabaseTab tab = tabs.getSelected();

                        // Rebuild the content area.
                        scrollableContent.clear();
                        scrollableContent.init(
                                tab.getMode(),
                                individual,
                                scrollableContent.getWidth() / 2,
                                0);
                        tab.createElements(scrollableContent, individual, stack);

                        // Update the scrollbar.
                        int invisibleArea = scrollable.getInvisibleArea();

                        if (invisibleArea > 0) {
                            scrollBar.setParameters(this, 0, invisibleArea, 1);
                            scrollBar.show();
                        } else {
                            scrollBar.setValue(0);
                            scrollBar.hide();
                        }

                        return;
                    }

                    tabs.setPlugin(null);
                }
            }
        }

        // Show the help text when no analyzed specimen is available.
        scrollableContent.clear();

        Font font = Minecraft.getInstance().font;
        String key = "for.gui.portablealyzer.help";
        String helpText = Translator.translateToLocal(key);

        List<net.minecraft.network.chat.FormattedText> lines =
                font.getSplitter().splitLines(
                        helpText,
                        scrollable.getWidth(),
                        net.minecraft.network.chat.Style.EMPTY);

        for (net.minecraft.network.chat.FormattedText line : lines) {
            scrollableContent.label(line.getString());
        }

        scrollBar.hide();
    }

    public void drawTooltip(Screen screen, int mouseX, int mouseY) {
        // Tooltip rendering is handled by the owning screen.
    }

    @Override
    public boolean isFocused(int mouseX, int mouseY) {
        return isMouseOver();
    }

    @Override
    public void onScroll(int value) {
        scrollable.onScroll(value);
    }

    private boolean canAdd() {
        return selectedSlot + 1 < getSlotCount();
    }

    private boolean canSubtract() {
        int previousSlot = selectedSlot - 1;
        return previousSlot < getSlotCount() && previousSlot >= 0;
    }

    public void add() {
        setSelectedSlot(selectedSlot + 1);
    }

    private void subtract() {
        setSelectedSlot(selectedSlot - 1);
    }

    private int getSlotCount() {
        return provider.getSlotCount();
    }

    public void setSelectedSlot(int selectedSlot) {
        int oldSelected = this.selectedSlot;
        this.selectedSlot = selectedSlot;
        onSelection(selectedSlot, oldSelected != selectedSlot);
    }

    private void onSelection(int selectedSlot, boolean changed) {
        leftButton.setEnabled(canSubtract());
        rightButton.setEnabled(canAdd());

        if (changed) {
            update();
        }

        provider.onSelection(selectedSlot, changed);
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    public void updateSelected() {
        if (provider.onUpdateSelected()) {
            return;
        }

        int slotCount = getSlotCount();

        if (slotCount <= 0) {
            setSelectedSlot(-1);
            return;
        }

        if (slotCount > selectedSlot && selectedSlot != -1) {
            return;
        }

        setSelectedSlot(provider.getFirstSlot());
    }

    @Override
    public int getSelected() {
        return selectedSlot;
    }
}

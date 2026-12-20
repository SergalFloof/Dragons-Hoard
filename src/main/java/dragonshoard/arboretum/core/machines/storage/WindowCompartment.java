package dragonshoard.arboretum.core.machines.storage;


import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.ITexture;
import dragonshoard.arboretum.api.core.gui.events.EventHandlerOrigin;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.ControlTextEdit;
import dragonshoard.arboretum.core.gui.controls.button.ControlButton;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.page.ControlPage;
import dragonshoard.arboretum.core.gui.controls.page.ControlPages;
import dragonshoard.arboretum.core.gui.controls.tab.ControlTabBar;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.events.EventTextEdit;
import dragonshoard.arboretum.core.gui.events.EventValueChanged;
import dragonshoard.arboretum.core.gui.geometry.CraftGUIUtil;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.EnumColor;
import dragonshoard.arboretum.core.gui.minecraft.IWindowAffectsShiftClick;
import dragonshoard.arboretum.core.gui.minecraft.MinecraftGUI;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlide;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlotArray;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlTabIcon;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.arboretum.core.gui.window.Panel;
import dragonshoard.arboretum.core.gui.window.WindowMachine;
import dragonshoard.arboretum.core.machines.IMachine;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachinePackage;
import dragonshoard.arboretum.core.machines.transfer.TransferRequest;
import dragonshoard.core.util.Translator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class WindowCompartment extends WindowMachine implements IWindowAffectsShiftClick {

    private final Map<Panel, Integer> panels;
    private ControlTextEdit tabName;
    private ControlItemDisplay tabIcon;
    private ControlColourSelector tabColour;
    private int currentTab;

    public WindowCompartment(
            Player player,
            @Nullable Container inventory,
            Dist side
    ) {
        super(320, 226, player, inventory, side);
        this.panels = new HashMap<>();
        this.currentTab = 0;
    }

    // TODO: Clean up and localise.
    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        Container inventory = this.getInventory();
        IMachine machine = Machine.getMachine(inventory);
        MachinePackage machinePackage = machine.getPackage();

        this.setTitle(machinePackage.getDisplayName());

        int x = 16;
        final int y = 32;

        ComponentCompartmentInventory inv =
                machine.getInterface(ComponentCompartmentInventory.class);

        Integer[] tabs1 = new Integer[0];
        Integer[] tabs2 = new Integer[0];

        if (inv.getTabCount() == 4) {
            tabs1 = new Integer[]{0, 1};
            tabs2 = new Integer[]{2, 3};
        }

        if (inv.getTabCount() == 6) {
            tabs1 = new Integer[]{0, 1, 2};
            tabs2 = new Integer[]{3, 4, 5};
        }

        if (inv.getTabCount() == 8) {
            tabs1 = new Integer[]{0, 1, 2, 3};
            tabs2 = new Integer[]{4, 5, 6, 7};
        }

        final boolean doubleTabbed = tabs2.length > 0;
        final int compartmentPageWidth = 16 + 18 * inv.getPageSize() / 5;
        final int compartmentPageHeight = 106;
        final int compartmentWidth = compartmentPageWidth + (doubleTabbed ? 48 : 24);
        final int compartmentHeight = compartmentPageHeight;

        final Control controlCompartment =
                new Control(this, x, y, compartmentWidth, compartmentHeight);

        final ControlTabBar<Integer> tab = new ControlTabBar<>(
                controlCompartment,
                0,
                0,
                24,
                compartmentPageHeight,
                Alignment.LEFT,
                Arrays.asList(tabs1),
                (x1, y1, w, h, value) ->
                        new CompartmentTabIcon(this, x1, y1, w, h, value)
        );

        final String[] tabHelp = {
                Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.tab_help.title"),
                Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.tab_help.description")
        };

        tab.addHelp(tabHelp);

        tab.addEventHandler(
                EventValueChanged.class,
                EventHandlerOrigin.DIRECT_CHILD,
                tab,
                event -> {
                    if (event.getValue() == null) {
                        return;
                    }

                    CompoundTag nbt = new CompoundTag();
                    int selectedTab = (Integer) event.getValue();
                    nbt.putByte("i", (byte) selectedTab);

                    Window.get(tab).sendClientAction("tab-change", nbt);
                    WindowCompartment.this.currentTab = selectedTab;
                }
        );

        x += 24;

        final ControlPages<Integer> compartmentPages = new ControlPages<>(
                controlCompartment,
                24,
                0,
                compartmentPageWidth,
                compartmentPageHeight
        );

        final ControlPage[] page = new ControlPage[inv.getTabCount()];

        for (int p = 0; p < inv.getTabCount(); ++p) {
            page[p] = new ControlPage<>(compartmentPages, p);
        }

        CraftGUIUtil.linkWidgets(tab, compartmentPages);

        int i = 0;

        for (int p = 0; p < inv.getTabCount(); ++p) {
            final ControlPage thisPage = page[p];
            final Panel panel = new CompartmentCenterPanel(this, thisPage);

            this.panels.put(panel, p);

            final int[] slotsIDs = new int[inv.getPageSize()];

            for (int k = 0; k < inv.getPageSize(); ++k) {
                slotsIDs[k] = i++;
            }

            new ControlSlotArray.Builder(
                    thisPage,
                    8,
                    8,
                    inv.getPageSize() / 5,
                    5
            ).create(slotsIDs);
        }

        x += compartmentPageWidth;

        if (tabs2.length > 0) {
            final ControlTabBar<Integer> tab2 = new ControlTabBar<>(
                    controlCompartment,
                    24 + compartmentPageWidth,
                    0,
                    24,
                    compartmentPageHeight,
                    Alignment.RIGHT,
                    Arrays.asList(tabs2),
                    (x1, y1, w, h, value) ->
                            new CompartmentTabIcon(this, x1, y1, w, h, value)
            );

            tab2.setValue(tabs1[0]);
            tab2.addHelp(tabHelp);

            tab2.addEventHandler(
                    EventValueChanged.class,
                    EventHandlerOrigin.DIRECT_CHILD,
                    tab2,
                    event -> {
                        if (event.getValue() == null) {
                            return;
                        }

                        CompoundTag nbt = new CompoundTag();
                        int selectedTab = (Integer) event.getValue();
                        nbt.putByte("i", (byte) selectedTab);

                        Window.get(tab).sendClientAction("tab-change", nbt);
                        WindowCompartment.this.currentTab = selectedTab;
                    }
            );

            CraftGUIUtil.linkWidgets(tab2, compartmentPages);
            x += 24;
        }

        x += 16;

        this.setSize(new Point(
                Math.max(32 + compartmentWidth, 252),
                this.getHeight()
        ));

        controlCompartment.setPosition(new Point(
                (this.getWidth() - controlCompartment.getWidth()) / 2,
                controlCompartment.getYPos()
        ));

        new ControlPlayerInventory(this, true);

        final ControlSlide slide = new ControlSlide(
                this,
                0,
                134,
                136,
                92,
                Alignment.LEFT
        );

        slide.setLabel(Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.properties"));
        slide.setSlide(false);
        slide.addHelp(Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.properties"));
        slide.addHelp(Translator.translateToLocal(
                "dragonshoard.arboretum.gui.compartment.properties_help"
        ));

        final Panel tabPropertyPanel = new Panel(
                slide,
                16,
                8,
                112,
                76,
                MinecraftGUI.PanelType.GRAY
        );

        int y2 = 4;

        new ControlText(tabPropertyPanel, new Point(4, y2), Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.tab_name_label"));

        final Panel parent = tabPropertyPanel;
        final int x2 = 4;

        y2 += 12;

        this.tabName = new ControlTextEdit(parent, x2, y2, 104, 12);

        this.tabName.addEventHandler(
                EventTextEdit.class,
                EventHandlerOrigin.SELF,
                this.tabName,
                event -> {
                    CompartmentTab currentTab = WindowCompartment.this.getCurrentTab();
                    currentTab.setName(event.getValue());

                    CompoundTag nbt = new CompoundTag();
                    currentTab.writeToNBT(nbt);

                    WindowCompartment.this.sendClientAction("comp-change-tab", nbt);
                }
        );

        y2 += 20;

        new ControlText(tabPropertyPanel, new Point(4, y2), Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.tab_icon_label"));

        this.tabIcon = new ControlItemDisplay(
                tabPropertyPanel,
                58,
                y2 - 4
        );

        this.tabIcon.setItemStack(new ItemStack(Items.PAPER));
        this.tabIcon.addAttribute(Attribute.MOUSE_OVER);

        this.tabIcon.addSelfEventHandler(EventMouse.Down.class, event -> {
            if (WindowCompartment.this.getHeldItemStack().isEmpty()) {
                return;
            }

            CompartmentTab currentTab = WindowCompartment.this.getCurrentTab();
            ItemStack stack = WindowCompartment.this.getHeldItemStack().copy();
            stack.setCount(1);

            currentTab.setIcon(stack);

            CompoundTag nbt = new CompoundTag();
            currentTab.writeToNBT(nbt);

            WindowCompartment.this.sendClientAction("comp-change-tab", nbt);
        });

        this.tabColour = new ControlColourSelector(
                tabPropertyPanel,
                82,
                y2 - 4,
                16,
                16,
                EnumColor.WHITE
        );

        this.tabIcon.addHelp(Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.current_tab_icon"));
        this.tabIcon.addHelp(Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.change_icon_help"));

        y2 += 20;

        new ControlText(tabPropertyPanel, new Point(4, y2), Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.color_label"));

        final int cw = 8;

        final Panel panelColour = new Panel(
                tabPropertyPanel,
                40,
                y2 - 4,
                cw * 8 + 2,
                cw * 2 + 1,
                MinecraftGUI.PanelType.GRAY
        );

        for (int cc = 0; cc < 16; ++cc) {
            final ControlColourSelector color = new ControlColourSelector(
                    panelColour,
                    1 + cw * (cc % 8),
                    1 + cw * (cc / 8),
                    cw,
                    cw,
                    EnumColor.values()[cc]
            );

            color.addSelfEventHandler(EventMouse.Down.class, event -> {
                CompartmentTab currentTab = WindowCompartment.this.getCurrentTab();
                currentTab.setColor(color.getValue());

                CompoundTag nbt = new CompoundTag();
                currentTab.writeToNBT(nbt);

                WindowCompartment.this.sendClientAction("comp-change-tab", nbt);
            });

            color.addHelp(Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.color_selector"));
            color.addHelp(Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.color_help"));
        }

        y2 += 20;

        final ControlButton searchButton = new SearchButton(
                this,
                controlCompartment,
                compartmentWidth,
                compartmentPageHeight
        );

        searchButton.addHelp(Translator.translateToLocal(
                "dragonshoard.arboretum.gui.compartment.search"
        ));
        searchButton.addHelp(Translator.translateToLocal(
                "dragonshoard.arboretum.gui.compartment.search_help"
        ));
    }

    @OnlyIn(Dist.CLIENT)
    public void createSearchDialog() {
        new SearchDialog(this);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onUpdateClient() {
        super.onUpdateClient();
        this.updateTabs();
    }

    @OnlyIn(Dist.CLIENT)
    public void updateTabs() {
        CompartmentTab currentTab = this.getCurrentTab();

        this.tabName.setValue(currentTab.getName());
        this.tabIcon.setItemStack(currentTab.getIcon());
        this.tabColour.setValue(currentTab.getColor());
    }

    @Override
    public void receiveGuiNBTOnServer(
            Player player,
            String name,
            CompoundTag nbt
    ) {
        super.receiveGuiNBTOnServer(player, name, nbt);

        if (name.equals("tab-change")) {
            this.currentTab = nbt.getByte("i");
        }
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.title");
    }

    @Override
    protected String getModId() {
        return Constants.MOD_ID;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "compartment";
    }

    @Override
    public void alterRequest(TransferRequest request) {
        if (request.getDestination() == this.getInventory()) {
            ComponentCompartmentInventory inv = Machine.getMachine(
                    this.getInventory()
            ).getInterface(ComponentCompartmentInventory.class);

            request.setTargetSlots(inv.getSlotsForTab(this.currentTab));
        }
    }

    public CompartmentTab getTab(int index) {
        return Machine.getInterface(
                ComponentCompartmentInventory.class,
                this.getInventory()
        ).getTab(index);
    }

    public CompartmentTab getCurrentTab() {
        return this.getTab(this.currentTab);
    }

    private static class CompartmentTabIcon extends ControlTabIcon<Integer> {

        private final WindowCompartment windowCompartment;

        public CompartmentTabIcon(
                WindowCompartment windowCompartment,
                int x,
                int y,
                int width,
                int height,
                Integer value
        ) {
            super(x, y, width, height, value);
            this.windowCompartment = windowCompartment;
        }

        @Override
        public ItemStack getItemStack() {
            CompartmentTab tab = this.windowCompartment.getTab(this.value);
            return tab.getIcon();
        }

        @Override
        public String getName() {
            return this.windowCompartment.getTab(this.value).getName();
        }

        @Override
        public int getOutlineColour() {
            return this.windowCompartment.getTab(this.value).getColor().getColor();
        }

        @Override
        public boolean hasOutline() {
            return true;
        }
    }

    private static class CompartmentCenterPanel extends Panel {

        private final WindowCompartment windowCompartment;

        public CompartmentCenterPanel(
                WindowCompartment windowCompartment,
                ControlPage thisPage
        ) {
            super(
                    thisPage,
                    0,
                    0,
                    thisPage.getWidth(),
                    thisPage.getHeight(),
                    MinecraftGUI.PanelType.BLACK
            );

            this.windowCompartment = windowCompartment;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void onRenderForeground(int guiWidth, int guiHeight) {
            ITexture texture = CraftGUI.RENDER.getTexture(CraftGUITexture.TAB_OUTLINE);

            CompartmentTab tab = this.windowCompartment.getTab(
                    this.windowCompartment.panels.get(this)
            );

            RenderUtil.setColour(tab.getColor().getColor());
            CraftGUI.RENDER.texture(texture, this.getArea().inset(3));
        }
    }

    private static class SearchButton extends ControlButton {

        private final WindowCompartment windowCompartment;

        public SearchButton(
                WindowCompartment windowCompartment,
                Control controlCompartment,
                int compartmentWidth,
                int compartmentPageHeight
        ) {
            super(
                    controlCompartment,
                    compartmentWidth - 24 - 64 - 8,
                    compartmentPageHeight,
                    64,
                    16,
                    Translator.translateToLocal("dragonshoard.arboretum.gui.compartment.search")
            );

            this.windowCompartment = windowCompartment;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        protected void onMouseClick(EventMouse.Down event) {
            this.windowCompartment.createSearchDialog();
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void onRenderBackground(int guiWidth, int guiHeight) {
            Object texture = this.isMouseOver()
                    ? CraftGUITexture.TAB_HIGHLIGHTED
                    : CraftGUITexture.TAB;

            CraftGUI.RENDER.texture(
                    CraftGUI.RENDER.getTexture(texture).crop(Alignment.BOTTOM, 8),
                    this.getArea()
            );
        }
    }
}
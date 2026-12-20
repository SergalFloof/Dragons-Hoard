package dragonshoard.arboretum.core.gui.minecraft;

import com.google.common.base.Preconditions;
import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.core.gui.IForestryTexture;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.ITooltipHelp;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.TopLevelWidget;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.events.EventWidget;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlHelp;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlInfo;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlPowerSystem;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlot;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlUser;
import dragonshoard.arboretum.core.gui.minecraft.control.EnumHighlighting;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.stylesheet.StyleSheetManager;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.arboretum.core.gui.resource.textures.StandardTexture;
import dragonshoard.arboretum.core.gui.resource.textures.Texture;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.inventory.IInventoryMachine;
import dragonshoard.arboretum.core.machines.network.INetwork;
import dragonshoard.arboretum.core.machines.power.PowerSystem;
import dragonshoard.arboretum.core.network.packets.PacketGuiAction;
import dragonshoard.arboretum.core.render.ForestryResource;
import dragonshoard.arboretum.core.render.ForestryResourceManager;
import dragonshoard.arboretum.core.render.ResourceType;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.Container;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.inventory.MenuType;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.Deque;

public abstract class Window extends TopLevelWidget implements INetwork.ReceiveGuiNBT {

	private static final ThreadLocal<MenuContext> MENU_CONTEXT =
	        new ThreadLocal<>();

	private record MenuContext(MenuType<?> menuType, int containerId) {
	}

	public static <T extends Window> T createWithMenu(
	        final MenuType<?> menuType,
	        final int containerId,
	        final Supplier<T> factory
	) {
	    MENU_CONTEXT.set(new MenuContext(menuType, containerId));

	    try {
	        return factory.get();
	    } finally {
	        MENU_CONTEXT.remove();
	    }
	}
	
	
	private final Dist side;

    protected int titleButtonLeft;
    protected int titleButtonRight;

    @Nullable
    private GuiCraftGUI gui;

    private final ContainerCraftGUI container;
    private final WindowInventory windowInventory;

    @Nullable
    private ControlText title;

    @Nullable
    private StandardTexture bgText1;

    @Nullable
    private StandardTexture bgText2;

    private boolean hasBeenInitialised;

    private final Player player;

    @Nullable
    private final Container entityInventory;

    public Window(
            final int width,
            final int height,
            final Player player,
            @Nullable final Container inventory,
            final Dist side
    ) {
        this.titleButtonLeft = 8;
        this.titleButtonRight = 8;
        this.bgText1 = null;
        this.bgText2 = null;
        this.hasBeenInitialised = false;

        this.side = side;
        this.player = player;
        this.entityInventory = inventory;

        final MenuContext menuContext = MENU_CONTEXT.get();

        if (menuContext == null) {
            throw new IllegalStateException(
                    "Window created without a registered menu context."
            );
        }

        this.container = new ContainerCraftGUI(
                menuContext.menuType(),
                menuContext.containerId(),
                this
        );
        this.windowInventory = new WindowInventory(this);

        if (side == Dist.CLIENT) {
            this.setSize(new Point(width, height));
            this.gui = new GuiCraftGUI(this);

            for (final EnumHighlighting highlighting : EnumHighlighting.values()) {
                ControlSlot.highlighting.put(highlighting, new ArrayList<>());
            }

            CraftGUI.RENDER.setStyleSheet(StyleSheetManager.getDefaultSheet());

            this.titleButtonLeft = -14;

            if (this.showHelpButton()) {
                new ControlHelp(this, this.titleButtonLeft += 22, 8);
            }

            final String showInfoButton = this.showInfoButton();

            if (showInfoButton != null) {
                new ControlInfo(
                        this,
                        this.titleButtonLeft += 22,
                        8,
                        showInfoButton
                );
            }

            this.addSelfEventHandler(EventWidget.ChangeSize.class, event -> {
                if (Window.this.isClient()) {
                    Window.this.getGui().resize(Window.this.getSize());

                    if (Window.this.title != null) {
                        Window.this.title.setSize(
                                new Point(
                                        Window.this.getWidth(),
                                        Window.this.title.getHeight()
                                )
                        );
                    }
                }
            });
        }
    }

    @SuppressWarnings("unchecked")
    public static <T extends Window> T get(final IWidget widget) {
        return (T) widget.getTopParent();
    }

    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        final Deque<IWidget> queue = this.calculateMousedOverWidgets();

        while (!queue.isEmpty()) {
            final IWidget widget = queue.removeFirst();

            if (widget.isEnabled()
                    && widget.isVisible()
                    && widget.calculateIsMouseOver()) {

                if (widget instanceof ITooltip tooltipWidget) {
                    tooltipWidget.getTooltip(tooltip, tooltipFlag);

                    if (tooltip.exists()) {
                        return;
                    }
                }

                if (widget.hasAttribute(Attribute.BLOCK_TOOLTIP)) {
                    return;
                }
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    public boolean getHelpTooltip(
            final MinecraftTooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        final Deque<IWidget> queue = this.calculateMousedOverWidgets();

        while (!queue.isEmpty()) {
            final IWidget widget = queue.removeFirst();

            if (widget.isEnabled()
                    && widget.isVisible()
                    && widget.calculateIsMouseOver()) {

                if (widget instanceof ITooltipHelp tooltipWidget) {
                    tooltipWidget.getHelpTooltip(tooltip, tooltipFlag);

                    if (tooltip.exists()) {
                        return true;
                    }
                }

                if (widget.hasAttribute(Attribute.BLOCK_TOOLTIP)) {
                    return true;
                }
            }
        }

        return false;
    }

    protected abstract String getModId();

    protected abstract String getBackgroundTextureName();

    public IForestryTexture getBackgroundTextureFile(final int index) {
        return new BackgroundTexture(this, index);
    }

    public boolean showHelpButton() {
        return Machine.getInterface(
                IInventoryMachine.class,
                this.getInventory()
        ) != null;
    }

    @Nullable
    public String showInfoButton() {
        final IMachineInformation machineInformation =
                Machine.getInterface(
                        IMachineInformation.class,
                        this.getInventory()
                );

        if (machineInformation != null) {
            return machineInformation.getInformation();
        }

        return null;
    }

    public void setTitle(final String title) {
        this.title = new ControlTextCentered(this, 12, title);
        this.title.setColor(4210752);
    }

    @OnlyIn(Dist.CLIENT)
    public final GuiCraftGUI getGui() {
        Preconditions.checkState(
                this.gui != null,
                "Tried to get GUI on server side"
        );

        return this.gui;
    }

    public final ContainerCraftGUI getContainer() {
        return this.container;
    }

    public final WindowInventory getWindowInventory() {
        return this.windowInventory;
    }

    @OnlyIn(Dist.CLIENT)
    public final void initGui() {
        if (this.hasBeenInitialised) {
            return;
        }

        this.bgText1 = new StandardTexture(
                0,
                0,
                256,
                256,
                this.getBackgroundTextureFile(1)
        );

        if (this.getSize().xPos() > 256) {
            this.bgText2 = new StandardTexture(
                    0,
                    0,
                    256,
                    256,
                    this.getBackgroundTextureFile(2)
            );
        }

        if (Minecraft.getInstance()
                .getResourceManager()
                .getResource(this.bgText1.getTexture())
                .isEmpty()) {
            this.bgText1 = null;
            this.bgText2 = null;
        }

        this.initialiseClient();
        this.hasBeenInitialised = true;
    }

    /**
     * Initialise the window on the client side.
     */
    @OnlyIn(Dist.CLIENT)
    public abstract void initialiseClient();

    /**
     * Initialise the window on the server side.
     */
    public void initialiseServer() {
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        RenderUtil.setColour(0xffffff);

        if (this.getBackground1() != null) {
            CraftGUI.RENDER.texture(
                    this.getBackground1(),
                    Point.ZERO
            );
        }

        if (this.getBackground2() != null) {
            CraftGUI.RENDER.texture(
                    this.getBackground2(),
                    new Point(256, 0)
            );
        }

        RenderUtil.setColour(this.getColor());

        CraftGUI.RENDER.texture(
                CraftGUITexture.WINDOW,
                this.getArea()
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onUpdateClient() {
        super.onUpdateClient();

        ControlSlot.highlighting
                .get(EnumHighlighting.HELP)
                .clear();

        ControlSlot.shiftClickActive = false;
    }

    public Player getPlayer() {
        return this.player;
    }

    public GameProfile getUsername() {
        return this.player.getGameProfile();
    }

    public net.minecraft.world.item.ItemStack getHeldItemStack() {
        final AbstractContainerMenu menu = this.player.containerMenu;
        return menu.getCarried();
    }

    @Nullable
    public Container getInventory() {
        return this.entityInventory;
    }

    /**
     * Called if the player closes the window.
     */
    public void onClose() {
    }

    public boolean isServer() {
        return !this.isClient();
    }

    public boolean isClient() {
        return this.side == Dist.CLIENT;
    }

    public Level getWorld() {
        return this.player.level();
    }

    public void sendClientAction(
            final String name,
            final CompoundTag action
    ) {
        action.putString("type", name);

        NetworkUtil.sendToServer(
        		new PacketGuiAction(this.container, action)
        );
    }

    @Override
    public void receiveGuiNBTOnServer(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void receiveGuiNBTOnClient(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        if (name.equals("username")) {
            final int width = this.getWidth();
            final int buttonRight = this.titleButtonRight + 16;

            this.titleButtonRight = buttonRight;

            new ControlUser(
                    this,
                    width - buttonRight,
                    8,
                    nbt.getString("username")
            );

            this.titleButtonRight += 6;
        }

        if (name.equals("power-system")) {
            final int width = this.getWidth();
            final int buttonRight = this.titleButtonRight + 16;

            this.titleButtonRight = buttonRight;

            new ControlPowerSystem(
                    this,
                    width - buttonRight,
                    8,
                    PowerSystem.get(nbt.getByte("system"))
            );

            this.titleButtonRight += 6;
        }
    }

    public void onWindowInventoryChanged() {
    }

    @Nullable
    public Texture getBackground1() {
        return this.bgText1;
    }

    @Nullable
    public Texture getBackground2() {
        return this.bgText2;
    }

    private static class BackgroundTexture implements IForestryTexture {

        private final int index;
        private final Window window;

        public BackgroundTexture(final Window window, final int index) {
            this.index = index;
            this.window = window;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public ForestryResource getTexture() {
            return ForestryResourceManager.getInstance().getPNG(
                    this.window.getModId(),
                    ResourceType.GUI,
                    this.window.getBackgroundTextureName()
                            + (this.index == 1 ? "" : this.index)
            );
        }
    }
}

package dragonshoard.arboretum.core.machines.storage;

import java.io.IOException;

import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.core.gui.IGuiActionReceiver;
import dragonshoard.arboretum.core.gui.minecraft.EnumColor;
import dragonshoard.arboretum.core.gui.slots.SlotForestry;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.TileEntityMachine;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.packets.PacketGuiAction;
import dragonshoard.arboretum.core.network.packets.PacketGuiUpdate;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerCompartment extends ContainerTile<TileEntityMachine>
        implements IGuiActionReceiver, IStreamableGui {

    public static final int GUI_HEIGHT = 226;

    private static final int SLOT_ROWS = 5;
    private static final int PLAYER_INVENTORY_WIDTH = 220;

    private final ComponentCompartmentInventory inventory;

    private int currentTab;

    private CompoundTag previousGuiState;

    public ContainerCompartment(
            int containerId,
            Inventory playerInventory,
            TileEntityMachine tile
    ) {
        super(MenuRegistry.COMPARTMENT.get(), containerId, tile);

        Machine machine = tile.getMachine();

        if (machine == null) {
            throw new IllegalStateException(
                    "Compartment machine has not been initialized."
            );
        }

        ComponentCompartmentInventory compartmentInventory =
                machine.getInterface(ComponentCompartmentInventory.class);

        if (compartmentInventory == null) {
            throw new IllegalStateException(
                    "Machine does not contain a compartment inventory."
            );
        }

        this.inventory = compartmentInventory;
        this.currentTab = 0;

        addPlayerInventoryWide(playerInventory);

        int columns = inventory.getPageSize() / SLOT_ROWS;
        int gridWidth = columns * 18;
        int gridX = (getScreenWidth(inventory) - gridWidth) / 2;
        int gridY = 42;

        for (int tab = 0; tab < inventory.getTabCount(); tab++) {
            for (int row = 0; row < SLOT_ROWS; row++) {
                for (int column = 0; column < columns; column++) {
                    int inventoryIndex =
                            tab * inventory.getPageSize()
                                    + row * columns
                                    + column;

                    addSlot(new CompartmentSlot(
                            inventory,
                            inventoryIndex,
                            gridX + column * 18,
                            gridY + row * 18,
                            this,
                            tab
                    ));
                }
            }
        }
    }

    public ContainerCompartment(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        this(
                containerId,
                playerInventory,
                getTile(playerInventory, data)
        );
    }

    private static TileEntityMachine getTile(
            Inventory playerInventory,
            FriendlyByteBuf data
    ) {
        BlockPos pos = data.readBlockPos();

        if (playerInventory.player.level().getBlockEntity(pos)
                instanceof TileEntityMachine tile) {
            return tile;
        }

        throw new IllegalStateException(
                "No compartment machine found at " + pos
        );
    }

    private void addPlayerInventoryWide(Inventory playerInventory) {
        int screenWidth = getScreenWidth(inventory);
        int x = (screenWidth - PLAYER_INVENTORY_WIDTH) / 2;
        int y = 160;

        // Main inventory: 9 columns by 3 rows.
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        playerInventory,
                        9 + column + row * 9,
                        x + 58 + column * 18,
                        y + row * 18
                ));
            }
        }

        // Hotbar arranged as a 3 by 3 group.
        for (int slot = 0; slot < 9; slot++) {
            addSlot(new Slot(
                    playerInventory,
                    slot,
                    x + slot % 3 * 18,
                    y + slot / 3 * 18
            ));
        }
    }

    public static int getScreenWidth(
            ComponentCompartmentInventory inventory
    ) {
        int columns = inventory.getPageSize() / SLOT_ROWS;
        int pageWidth = 16 + columns * 18;
        int tabWidth = inventory.getTabCount() > 4 ? 48 : 24;

        return Math.max(252, 32 + pageWidth + tabWidth);
    }

    public ComponentCompartmentInventory getInventory() {
        return inventory;
    }

    public int getTabCount() {
        return inventory.getTabCount();
    }

    public int getSelectedTab() {
        return currentTab;
    }

    public CompartmentTab getTab(int index) {
        return inventory.getTab(index);
    }

    public CompartmentTab getCurrentTab() {
        return getTab(currentTab);
    }

    public void selectTab(int tab) {
        if (tab < 0 || tab >= inventory.getTabCount()) {
            return;
        }

        currentTab = tab;

        CompoundTag action = new CompoundTag();
        action.putString("action", "select_tab");
        action.putInt("tab", tab);

        sendAction(action);
    }

    public void renameSelectedTab(String name) {
        CompoundTag action = new CompoundTag();
        action.putString("action", "rename_tab");
        action.putInt("tab", currentTab);
        action.putString("name", name);

        sendAction(action);
    }

    public void setSelectedTabIcon() {
        CompoundTag action = new CompoundTag();
        action.putString("action", "set_icon");
        action.putInt("tab", currentTab);

        sendAction(action);
    }

    public void cycleSelectedTabColor() {
        int nextColor =
                (getCurrentTab().getColor().ordinal() + 1)
                        % EnumColor.values().length;

        CompoundTag action = new CompoundTag();
        action.putString("action", "set_color");
        action.putInt("tab", currentTab);
        action.putInt("color", nextColor);

        sendAction(action);
    }

    private void sendAction(CompoundTag action) {
        if (tile.getLevel() != null && tile.getLevel().isClientSide) {
            NetworkUtil.sendToServer(new PacketGuiAction(this, action));
        }
    }

    @Override
    public void receiveGuiAction(Player player, CompoundTag action) {
        if (player.containerMenu != this || !stillValid(player)) {
            return;
        }

        String actionName = action.getString("action");
        int tabIndex = action.getInt("tab");

        if (tabIndex < 0 || tabIndex >= inventory.getTabCount()) {
            return;
        }

        CompartmentTab tab = inventory.getTab(tabIndex);

        switch (actionName) {
            case "select_tab" -> currentTab = tabIndex;

            case "rename_tab" -> {
                String name = action.getString("name");

                if (name.length() > 32) {
                    name = name.substring(0, 32);
                }

                tab.setName(name);
                tile.setChanged();
            }

            case "set_icon" -> {
                ItemStack carried = getCarried();

                if (!carried.isEmpty()) {
                    ItemStack icon = carried.copy();
                    icon.setCount(1);
                    tab.setIcon(icon);
                    tile.setChanged();
                }
            }

            case "set_color" -> {
                int colorIndex = action.getInt("color");
                EnumColor[] colors = EnumColor.values();

                if (colorIndex >= 0 && colorIndex < colors.length) {
                    tab.setColor(colors[colorIndex]);
                    tile.setChanged();
                }
            }

            default -> {
                return;
            }
        }

        previousGuiState = null;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        if (tile.getLevel() == null || tile.getLevel().isClientSide) {
            return;
        }

        CompoundTag currentState = createGuiState();

        if (!currentState.equals(previousGuiState)) {
            sendPacketToListeners(new PacketGuiUpdate(this, this));
            previousGuiState = currentState.copy();
        }
    }

    private CompoundTag createGuiState() {
        CompoundTag state = inventory.writeTabs();
        state.putInt("selectedTab", currentTab);
        return state;
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        data.writeVarInt(currentTab);
        data.writeNbt(inventory.writeTabs());
    }

    @Override
    public void readGuiData(PacketBufferForestry data) throws IOException {
        int selectedTab = data.readVarInt();
        CompoundTag tabs = data.readNbt();

        if (selectedTab >= 0 && selectedTab < inventory.getTabCount()) {
            currentTab = selectedTab;
        }

        if (tabs != null) {
            inventory.readTabs(tabs);
        }
    }

    private static class CompartmentSlot extends SlotForestry {

        private final ContainerCompartment menu;
        private final int tab;

        private CompartmentSlot(
                ComponentCompartmentInventory inventory,
                int slotIndex,
                int x,
                int y,
                ContainerCompartment menu,
                int tab
        ) {
            super(inventory, slotIndex, x, y);
            this.menu = menu;
            this.tab = tab;
        }

        @Override
        public boolean canShift() {
            return menu.getSelectedTab() == tab;
        }
    }
}

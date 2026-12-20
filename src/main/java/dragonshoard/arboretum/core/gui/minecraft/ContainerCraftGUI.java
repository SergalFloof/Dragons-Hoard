package dragonshoard.arboretum.core.gui.minecraft;


import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.core.gui.IGuiActionReceiver;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlot;
import dragonshoard.arboretum.core.gui.minecraft.control.EnumHighlighting;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.errors.ErrorState;
import dragonshoard.arboretum.core.machines.errors.IErrorStateSource;
import dragonshoard.arboretum.core.machines.network.INetwork;
import dragonshoard.arboretum.core.machines.power.IPoweredMachine;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.arboretum.core.machines.power.ITankMachine;
import dragonshoard.arboretum.core.machines.power.PowerInfo;
import dragonshoard.arboretum.core.machines.power.ProcessInfo;
import dragonshoard.arboretum.core.machines.power.TankInfo;
import dragonshoard.arboretum.core.machines.transfer.TransferRequest;
import dragonshoard.arboretum.core.machines.transfer.TransferResult;
import dragonshoard.arboretum.core.network.packets.PacketContainerUpdate;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ContainerCraftGUI extends AbstractContainerMenu
implements IGuiActionReceiver {

    private final Set<ServerPlayer> crafters = Sets.newConcurrentHashSet();

    private final Window window;

    private final Map<String, CompoundTag> syncedNBT;
    private final Map<String, CompoundTag> sentNBT;
    private final Map<Integer, TankInfo> syncedTanks;

    private PowerInfo syncedPower;
    private ProcessInfo syncedProcess;

    private int errorType;

    @Nullable
    private ErrorState error;

    private int mousedOverSlotNumber;

    public ContainerCraftGUI(
            final MenuType<?> menuType,
            final int containerId,
            final Window window
    ) {
        super(menuType, containerId);

        this.syncedNBT = new HashMap<>();
        this.sentNBT = new HashMap<>();
        this.syncedTanks = new HashMap<>();
        this.syncedPower = new PowerInfo();
        this.syncedProcess = new ProcessInfo();
        this.errorType = 0;
        this.error = null;
        this.mousedOverSlotNumber = -1;
        this.window = window;

        final var machine = Machine.getMachine(window.getInventory());

        if (this.window.isServer() && machine != null) {
            final GameProfile user = machine.getOwner();

            if (user != null) {
                final CompoundTag tag = new CompoundTag();
                tag.putString("username", user.getName());
                this.sendNBTToClient("username", tag);
            }
        }

        this.broadcastChanges();
    }
    
    @Override
    public void receiveGuiAction(Player player, CompoundTag action) {
        this.receiveNBTServer(player, action);
    }

    @Override
    public void removed(final Player player) {
        super.removed(player);

        if (player instanceof ServerPlayer serverPlayer) {
            this.crafters.remove(serverPlayer);
        }

        final WindowInventory inventory = this.window.getWindowInventory();

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (!inventory.dispenseOnClose(i)) {
                continue;
            }

            final ItemStack stack = inventory.getItem(i);

            if (stack.isEmpty()) {
                continue;
            }

            final TransferRequest request =
                    new TransferRequest(stack, player.getInventory());

            final TransferResult result = request.transfer(player, true);

            if (result.isSuccess()) {
                for (final ItemStack remaining : result.getRemaining()) {
                    if (!remaining.isEmpty()) {
                        player.drop(remaining, false);
                    }
                }
            }
        }
    }

    @Override
    public void clicked(
            final int slotNumber,
            final int dragType,
            final ClickType clickType,
            final Player player
    ) {
        if (slotNumber >= 0 && slotNumber < this.slots.size()) {
            final Slot slot = this.slots.get(slotNumber);

            if (slot instanceof CustomSlot customSlot && customSlot.handleClick()) {
                customSlot.onSlotClick(this, dragType, clickType, player);
                return;
            }
        }

        super.clicked(slotNumber, dragType, clickType, player);
    }

    public void sendNBTToClient(final String key, final CompoundTag nbt) {
        this.syncedNBT.put(key, nbt.copy());
    }

    @Override
    public boolean stillValid(final Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            this.crafters.add(serverPlayer);
            this.sentNBT.clear();
        }

        final Container inventory = this.window.getInventory();

        return inventory == null || inventory.stillValid(player);
    }

    @Override
    public final ItemStack quickMoveStack(final Player player, final int slotNumber) {
        if (slotNumber < 0 || slotNumber >= this.slots.size()) {
            return ItemStack.EMPTY;
        }

        final TransferRequest request = this.getShiftClickRequest(player, slotNumber);
        final ItemStack original = this.slots.get(slotNumber).getItem().copy();

        final TransferResult result = request.transfer(player, true);

        if (!result.isSuccess()) {
            return ItemStack.EMPTY;
        }

        final List<ItemStack> remaining = result.getRemaining();

        final Slot sourceSlot = this.slots.get(slotNumber);

        if (remaining.isEmpty() || remaining.get(remaining.size() - 1).isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.set(remaining.get(remaining.size() - 1));
        }

        sourceSlot.setChanged();

        return original;
    }

    private TransferRequest getShiftClickRequest(
            final Player player,
            final int slotNumber
    ) {
        final Slot clickedSlot = this.slots.get(slotNumber);
        final ItemStack stack = clickedSlot.getItem().copy();

        final Container playerInventory = player.getInventory();
        final Container machineInventory = this.window.getInventory();
        final Container windowInventory = this.window.getWindowInventory();

        final Container destination =
                clickedSlot.container == playerInventory
                        ? (machineInventory == null ? windowInventory : machineInventory)
                        : playerInventory;

        final TransferRequest request = new TransferRequest(stack, destination)
                .setOrigin(clickedSlot.container);

        if (destination == playerInventory) {
            final int[] targetSlots = new int[playerInventory.getContainerSize()];

            for (int i = 0; i < targetSlots.length; i++) {
                targetSlots[i] = i;
            }

            request.setTargetSlots(targetSlots);
        }

        if (this.window instanceof IWindowAffectsShiftClick affectsShiftClick) {
            affectsShiftClick.alterRequest(request);
        }

        return request;
    }

    public void tankClick(final Player player, final int slotID) {
        final Container inventory = this.window.getInventory();

        if (inventory == null) {
            return;
        }

        ItemStack heldItem = player.getMainHandItem();

        if (heldItem.isEmpty()) {
            heldItem = player.containerMenu.getCarried();
        }

        if (heldItem.isEmpty()) {
            return;
        }

        heldItem = heldItem.copy();

        final TransferRequest request =
                new TransferRequest(heldItem, inventory).setTargetTanks(slotID);

        final TransferResult result = request.transfer(player, true);

        if (!result.isSuccess()) {
            return;
        }

        final List<ItemStack> remaining = result.getRemaining();

        if (!remaining.isEmpty()) {
            final ItemStack heldItemResult = remaining.remove(remaining.size() - 1);
            player.containerMenu.setCarried(heldItemResult);

            if (!remaining.isEmpty()) {
                final IItemHandler itemHandler = new InvWrapper(inventory);

                for (final ItemStack stack : remaining) {
                    ItemHandlerHelper.insertItemStacked(itemHandler, stack, false);
                }
            }
        }
    }

    public boolean handleNBTServer(
            final Player player,
            final String name,
            final CompoundTag action
    ) {
        if (name.equals("tank-click")) {
            this.tankClick(player, action.getByte("id"));
        }

        if (name.equals("slot-reg")) {
            final int type = action.getByte("t");
            final int index = action.getShort("i");
            final int slotNumber = action.getShort("n");

            this.createServerSlot(
                    InventoryType.values()[Math.floorMod(type, InventoryType.values().length)],
                    index,
                    slotNumber
            );

            this.broadcastChanges();
        }

        return false;
    }

    public boolean handleNBTClient(
            final Player player,
            final String name,
            final CompoundTag action
    ) {
        if (name.startsWith("tank-update")) {
            this.onTankUpdate(action);
        } else if (name.equals("power-update")) {
            this.onPowerUpdate(action);
        } else if (name.equals("process-update")) {
            this.onProcessUpdate(action);
        } else if (name.equals("error-update")) {
            this.onErrorUpdate(action);
        } else if (name.equals("mouse-over-slot")) {
            this.onMouseOverSlot(player, action);
        } else if (name.equals("shift-click-info")) {
            this.onRecieveShiftClickHighlights(action);
        }

        return false;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        if (this.crafters.isEmpty()) {
            return;
        }

        this.sendTankChanges();

        final IPoweredMachine powered =
                Machine.getInterface(IPoweredMachine.class, this.window.getInventory());

        final IErrorStateSource errorSource =
                Machine.getInterface(IErrorStateSource.class, this.window.getInventory());

        final IProcess process =
                Machine.getInterface(IProcess.class, this.window.getInventory());

        if (powered != null && this.window.isServer()) {
            this.syncedNBT.put("power-update",
                    this.createPowerNBT(powered.getPowerInfo()));
        }

        if (process != null && this.window.isServer()) {
            this.syncedNBT.put("process-update",
                    this.createProcessNBT(process.getInfo()));
        }

        if (errorSource != null && this.window.isServer()) {
            this.syncedNBT.put("error-update",
                    this.createErrorNBT(errorSource));
        }

        final INetwork.SendGuiNBT machineSync =
                Machine.getInterface(INetwork.SendGuiNBT.class, this.window.getInventory());

        if (machineSync != null) {
            machineSync.sendGuiNBTToClient(this.syncedNBT);
        }

        this.sendChangesToPlayers();
    }

    private void sendTankChanges() {
        final ITankMachine tanks =
                Machine.getInterface(ITankMachine.class, this.window.getInventory());

        if (tanks == null || !this.window.isServer()) {
            return;
        }

        final TankInfo[] tankInfos = tanks.getTankInfos();

        for (int i = 0; i < tankInfos.length; i++) {
            final TankInfo tank = tankInfos[i];

            if (!this.getTankInfo(i).equals(tank)) {
                this.syncedNBT.put("tank-update-" + i, this.createTankNBT(i, tank));
                this.syncedTanks.put(i, tank);
            }
        }
    }

    private void sendChangesToPlayers() {
        final Map<String, CompoundTag> sentThisTime = new HashMap<>();

        for (final Map.Entry<String, CompoundTag> entry : this.syncedNBT.entrySet()) {
            final CompoundTag tag = entry.getValue().copy();
            tag.putString("type", entry.getKey());

            final CompoundTag lastSent = this.sentNBT.get(entry.getKey());

            if (lastSent == null || !lastSent.equals(tag)) {
                for (final ServerPlayer player : this.crafters) {
                	NetworkUtil.sendToPlayer(
                	        new PacketContainerUpdate(this, tag),
                	        player
                	);
                }

                sentThisTime.put(entry.getKey(), tag.copy());
            }
        }

        this.sentNBT.putAll(sentThisTime);
        this.syncedNBT.clear();
    }

    private CompoundTag createErrorNBT(final IErrorStateSource errorSource) {
        final CompoundTag tag = new CompoundTag();
        ErrorState state = null;

        if (errorSource.canWork() != null) {
            tag.putByte("type", (byte) 0);
            state = errorSource.canWork();
        } else if (errorSource.canProgress() != null) {
            tag.putByte("type", (byte) 1);
            state = errorSource.canProgress();
        }

        if (state != null) {
            state.writeToNBT(tag);
        }

        return tag;
    }

    public CompoundTag createPowerNBT(final PowerInfo powerInfo) {
        final CompoundTag tag = new CompoundTag();
        powerInfo.writeToNBT(tag);
        return tag;
    }

    public CompoundTag createProcessNBT(final ProcessInfo processInfo) {
        final CompoundTag tag = new CompoundTag();
        processInfo.writeToNBT(tag);
        return tag;
    }

    public CompoundTag createTankNBT(final int tank, final TankInfo tankInfo) {
        final CompoundTag tag = new CompoundTag();
        tankInfo.writeToNBT(tag);
        tag.putByte("tank", (byte) tank);
        return tag;
    }

    public void onTankUpdate(final CompoundTag nbt) {
        final int tankID = nbt.getByte("tank");
        final TankInfo tank = new TankInfo();
        tank.readFromNBT(nbt);
        this.syncedTanks.put(tankID, tank);
    }

    public void onProcessUpdate(final CompoundTag nbt) {
        this.syncedProcess = new ProcessInfo();
        this.syncedProcess.readFromNBT(nbt);
    }

    public void onPowerUpdate(final CompoundTag nbt) {
        this.syncedPower = new PowerInfo();
        this.syncedPower.readFromNBT(nbt);
    }

    public PowerInfo getPowerInfo() {
        return this.syncedPower;
    }

    public ProcessInfo getProcessInfo() {
        return this.syncedProcess;
    }

    public TankInfo getTankInfo(final int tank) {
        return this.syncedTanks.getOrDefault(tank, new TankInfo());
    }

    public void onErrorUpdate(final CompoundTag nbt) {
        this.errorType = nbt.getByte("type");
        this.error = nbt.contains("name")
                ? new ErrorState(nbt)
                : null;
    }

    @Nullable
    public ErrorState getErrorState() {
        return this.error;
    }

    public int getErrorType() {
        return this.errorType;
    }

    public CustomSlot[] getCustomSlots() {
        final List<CustomSlot> customSlots = new ArrayList<>();

        for (final Slot slot : this.slots) {
            if (slot instanceof CustomSlot customSlot) {
                customSlots.add(customSlot);
            }
        }

        return customSlots.toArray(new CustomSlot[0]);
    }

    public void setMouseOverSlot(final Slot slot) {
        if (slot.index != this.mousedOverSlotNumber) {
            this.mousedOverSlotNumber = slot.index;

            ControlSlot.highlighting
                    .get(EnumHighlighting.SHIFT_CLICK)
                    .clear();

            final CompoundTag tag = new CompoundTag();
            tag.putShort("slot", (short) slot.index);

            this.window.sendClientAction("mouse-over-slot", tag);
        }
    }

    private void onMouseOverSlot(final Player player, final CompoundTag data) {
        final int slotNumber = data.getShort("slot");

        if (slotNumber < 0 || slotNumber >= this.slots.size()) {
            return;
        }

        final TransferRequest request =
                this.getShiftClickRequest(player, slotNumber);

        request.transfer(player, false);

        final CompoundTag tag = new CompoundTag();
        final List<Integer> highlightedSlots = new ArrayList<>();

        for (final TransferRequest.TransferSlot transferSlot : request.getInsertedSlots()) {
            final CustomSlot slot = this.getSlot(
                    transferSlot.getInventory(),
                    transferSlot.getId()
            );

            if (slot != null) {
                highlightedSlots.add(slot.index);
            }
        }

        final int[] array = highlightedSlots.stream()
                .mapToInt(Integer::intValue)
                .toArray();

        tag.putIntArray("slots", array);
        tag.putShort("origin", (short) slotNumber);

        this.syncedNBT.put("shift-click-info", tag);
    }

    private void onRecieveShiftClickHighlights(final CompoundTag data) {
        ControlSlot.highlighting
                .get(EnumHighlighting.SHIFT_CLICK)
                .clear();

        for (final int slotNumber : data.getIntArray("slots")) {
            ControlSlot.highlighting
                    .get(EnumHighlighting.SHIFT_CLICK)
                    .add(slotNumber);
        }
    }

    @Nullable
    private CustomSlot getSlot(
            @Nullable final Container inventory,
            final int id
    ) {
        if (inventory == null) {
            return null;
        }

        for (final Slot slot : this.slots) {
            if (slot instanceof CustomSlot customSlot
                    && customSlot.container == inventory
                    && customSlot.getSlotIndex() == id) {
                return customSlot;
            }
        }

        return null;
    }

    public void receiveNBTServer(final Player player, final CompoundTag action) {
        final String name = action.getString("type");

        if (this.handleNBTServer(player, name, action)) {
            return;
        }

        this.window.receiveGuiNBTOnServer(player, name, action);

        final INetwork.ReceiveGuiNBT machine =
                Machine.getInterface(INetwork.ReceiveGuiNBT.class, this.window.getInventory());

        if (machine != null) {
            machine.receiveGuiNBTOnServer(player, name, action);
        }
    }

    public void receiveNBTClient(final Player player, final CompoundTag action) {
        final String name = action.getString("type");

        if (this.handleNBTClient(player, name, action)) {
            return;
        }

        this.window.receiveGuiNBTOnClient(player, name, action);

        final INetwork.ReceiveGuiNBT machine =
                Machine.getInterface(INetwork.ReceiveGuiNBT.class, this.window.getInventory());

        if (machine != null) {
            machine.receiveGuiNBTOnClient(player, name, action);
        }
    }

    protected Container getInventory(final InventoryType type) {
        return switch (type) {
            case MACHINE -> {
                final Container inventory = this.window.getInventory();
                Preconditions.checkState(
                        inventory != null,
                        "Window has no machine inventory: %s",
                        this.window
                );
                yield inventory;
            }
            case PLAYER -> this.window.getPlayer().getInventory();
            case WINDOW -> this.window.getWindowInventory();
        };
    }

    public Slot createClientSlot(final InventoryType type, final int index) {
        final Container inventory = this.getInventory(type);

        CustomSlot slot = this.getSlot(inventory, index);

        if (slot == null) {
            slot = new CustomSlot(inventory, index);
            this.addSlot(slot);
        }

        final CompoundTag tag = new CompoundTag();
        tag.putByte("t", (byte) type.ordinal());
        tag.putShort("i", (short) index);
        tag.putShort("n", (short) slot.index);

        this.window.sendClientAction("slot-reg", tag);

        return slot;
    }

    @Nullable
    private Slot createServerSlot(
            final InventoryType type,
            final int index,
            final int slotNumber
    ) {
        if (slotNumber < 0 || slotNumber > this.slots.size()) {
            return null;
        }

        if (slotNumber < this.slots.size()) {
            return this.slots.get(slotNumber);
        }

        final Container inventory = this.getInventory(type);
        final CustomSlot slot = new CustomSlot(inventory, index);

        this.addSlot(slot);

        return slot;
    }
    public Window getWindow() {
        return this.window;
    }
}
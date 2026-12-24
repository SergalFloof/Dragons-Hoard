
package dragonshoard.core.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;

import dragonshoard.core.gui.slot.IPhantomSlot;
import dragonshoard.core.gui.slot.SlotPhantom;
import dragonshoard.api.core.BCDebugging;
import dragonshoard.api.core.BCLog;
import dragonshoard.core.network.IPayloadWriter;
import dragonshoard.core.network.MessageContainer;
import dragonshoard.core.network.MessageManager;
import dragonshoard.core.network.PacketBufferBC;
import dragonshoard.core.tile.item.IItemHandlerAdv;
import dragonshoard.core.util.StackUtil;
import dragonshoard.core.util.data.IdAllocator;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.network.NetworkEvent;

public abstract class ContainerBC_Neptune extends AbstractContainerMenu {

    public static final boolean DEBUG =
            BCDebugging.shouldDebugLog("lib.container");

    protected static final IdAllocator IDS =
            new IdAllocator("container");

    public static final int NET_DATA = IDS.allocId("DATA");
    public static final int NET_WIDGET = IDS.allocId("WIDGET");
    public static final int NET_SET_PHANTOM =
            IDS.allocId("SET_PHANTOM");
    public static final int NET_SET_PHANTOM_MULTI =
            IDS.allocId("NET_SET_PHANTOM_MULTI");

    public final Player player;

    private final List<Widget_Neptune<?>> widgets =
            new ArrayList<>();

    protected ContainerBC_Neptune(Player player) {
        this(player, 0);
    }

    protected ContainerBC_Neptune(Player player, int containerId) {
        super((MenuType<?>) null, containerId);
        this.player = player;
    }

    public IdAllocator getIdAllocator() {
        return IDS;
    }

    protected void addFullPlayerInventory(int startX, int startY) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        player.getInventory(),
                        column + row * 9 + 9,
                        startX + column * 18,
                        startY + row * 18
                ));
            }
        }

        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(
                    player.getInventory(),
                    column,
                    startX + column * 18,
                    startY + 58
            ));
        }
    }

    protected void addFullPlayerInventory(int startY) {
        addFullPlayerInventory(8, startY);
    }

    protected <W extends Widget_Neptune<?>> W addWidget(W widget) {
        if (widget == null) {
            throw new NullPointerException("widget");
        }

        widgets.add(widget);
        return widget;
    }

    public ImmutableList<Widget_Neptune<?>> getWidgets() {
        return ImmutableList.copyOf(widgets);
    }

    @Override
    public ItemStack clicked(
            int slotId,
            int dragType,
            ClickType clickType,
            Player clickingPlayer
    ) {
        if (slotId < 0 || slotId >= slots.size()) {
            return super.clicked(
                    slotId,
                    dragType,
                    clickType,
                    clickingPlayer
            );
        }

        Slot slot = slots.get(slotId);

        if (!(slot instanceof IPhantomSlot phantom)) {
            return super.clicked(
                    slotId,
                    dragType,
                    clickType,
                    clickingPlayer
            );
        }

        ItemStack carried = getCarried();

        if (carried.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            ItemStack existing = slot.getItem();

            if (!StackUtil.canMerge(carried, existing)) {
                ItemStack copy = carried.copy();
                copy.setCount(1);
                slot.set(copy);
            } else if (phantom.canAdjustCount()
                    && existing.getCount() < existing.getMaxStackSize()) {
                ItemStack copy = existing.copy();
                copy.grow(1);
                slot.set(copy);
            }
        }

        slot.setChanged();
        return carried;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size() || slots.isEmpty()) {
            return ItemStack.EMPTY;
        }

        Slot slot = slots.get(index);

        if (slot == null || !slot.hasItem() || !slot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }

        ItemStack source = slot.getItem();
        ItemStack original = source.copy();

        int playerInventorySize = 36;

        if (slots.size() <= playerInventorySize) {
            return ItemStack.EMPTY;
        }

        boolean playerInventoryFirst =
                slots.get(0).container == player.getInventory();

        int machineEnd = playerInventoryFirst
                ? slots.size()
                : slots.size() - playerInventorySize;

        boolean moved;

        if (playerInventoryFirst) {
            if (index < playerInventorySize) {
                moved = moveItemStackTo(
                        source,
                        playerInventorySize,
                        slots.size(),
                        false
                );
            } else {
                moved = moveItemStackTo(
                        source,
                        0,
                        playerInventorySize,
                        true
                );
            }
        } else if (index < machineEnd) {
            moved = moveItemStackTo(
                    source,
                    machineEnd,
                    slots.size(),
                    false
            );
        } else {
            moved = moveItemStackTo(
                    source,
                    0,
                    machineEnd,
                    true
            );
        }

        if (!moved) {
            return ItemStack.EMPTY;
        }

        if (source.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        slot.onTake(player, source);
        return original;
    }

    public static ItemStack safeCopy(@Nullable ItemStack stack) {
        return stack == null ? null : stack.copy();
    }

    void sendWidgetData(
            Widget_Neptune<?> widget,
            IPayloadWriter writer
    ) {
        int widgetId = widgets.indexOf(widget);

        if (widgetId == -1) {
            if (DEBUG) {
                throw new IllegalArgumentException(
                        "Invalid widget request: " + widget
                );
            }

            BCLog.logger.warn(
                    "[lib.container] Received an invalid widget request."
            );
            return;
        }

        sendMessage(NET_WIDGET, buffer -> {
            buffer.writeShort(widgetId);
            writer.write(buffer);
        });
    }

    public final void sendMessage(int id) {
        sendMessage(
                id,
                buffer -> writeMessage(id, buffer)
        );
    }

    public final void sendMessage(int id, IPayloadWriter writer) {
        PacketBufferBC payload = PacketBufferBC.write(writer);

        MessageContainer message = new MessageContainer(
                containerId,
                id,
                payload
        );

        if (player.level().isClientSide) {
            MessageManager.sendToServer(message);
        } else if (player instanceof ServerPlayer serverPlayer) {
            MessageManager.sendTo(message, serverPlayer);
        } else {
            payload.release();
            throw new IllegalStateException(
                    "Cannot send a server container message for "
                            + player.getClass().getName()
            );
        }
    }

    public void writeMessage(int id, PacketBufferBC buffer) {
    }

    public void readMessage(
            int id,
            PacketBufferBC buffer,
            NetworkEvent.Context context
    ) throws IOException {
        boolean serverSide =
                context.getDirection().getReceptionSide().isServer();

        if (id == NET_WIDGET) {
            int widgetId = buffer.readUnsignedShort();

            if (widgetId >= widgets.size()) {
                if (DEBUG) {
                    BCLog.logger.warn(
                            "Received invalid widget ID " + widgetId
                    );
                }
                return;
            }

            Widget_Neptune<?> widget = widgets.get(widgetId);

            if (serverSide) {
                widget.handleWidgetDataServer(context, buffer);
            } else {
                widget.handleWidgetDataClient(context, buffer);
            }

            return;
        }

        if (serverSide) {
            if (id == NET_SET_PHANTOM) {
                readSingleSetPhantom(buffer, context);
            } else if (id == NET_SET_PHANTOM_MULTI) {
                int count = buffer.readUnsignedByte();

                for (int i = 0; i < count; i++) {
                    readSingleSetPhantom(buffer, context);
                }
            }
        }
    }

    private void readSingleSetPhantom(
            PacketBufferBC buffer,
            NetworkEvent.Context context
    ) {
        int index = buffer.readVarInt();
        ItemStack stack = buffer.readItem();

        if (index < 0 || index >= slots.size()) {
            logIllegalPhantomRequest(context, index, stack);
            return;
        }

        Slot slot = slots.get(index);

        if (!(slot instanceof SlotPhantom phantom)) {
            logIllegalPhantomRequest(context, index, stack);
            return;
        }

        IItemHandlerAdv handler = phantom.itemHandler;

        if (handler instanceof IItemHandlerModifiable modifiable
                && phantom.handlerIndex >= 0
                && phantom.handlerIndex < handler.getSlots()
                && handler.canSet(phantom.handlerIndex, stack)) {
            modifiable.setStackInSlot(phantom.handlerIndex, stack);
            return;
        }

        logIllegalPhantomRequest(context, index, stack);
    }

    private void logIllegalPhantomRequest(
            NetworkEvent.Context context,
            int index,
            ItemStack stack
    ) {
        ServerPlayer sender = context.getSender();
        String playerName = sender == null
                ? "unknown"
                : sender.getGameProfile().getName();

        BCLog.logger.warn(
                "[lib.container] Rejected phantom slot update. "
                        + "Player=" + playerName
                        + ", slot=" + index
                        + ", stack=" + stack
        );
    }

    public void sendSetPhantomSlot(
            IItemHandler handler,
            int index,
            ItemStack stack
    ) {
        sendSetPhantomSlot(findPhantomSlot(handler, index), stack);
    }

    public void sendSetPhantomSlots(
            IItemHandler handler,
            List<ItemStack> stacksToSet
    ) {
        if (handler.getSlots() < stacksToSet.size()) {
            throw new IllegalStateException(
                    "Too many stacks supplied for item handler."
            );
        }

        int[] indexes = new int[stacksToSet.size()];
        List<ItemStack> stacksToSend = new ArrayList<>();

        for (int i = 0; i < stacksToSet.size(); i++) {
            ItemStack stack = stacksToSet.get(i);

            if (stack != null) {
                indexes[stacksToSend.size()] =
                        findPhantomSlot(handler, i);
                stacksToSend.add(stack);
            }
        }

        indexes = Arrays.copyOf(indexes, stacksToSend.size());
        sendSetPhantomSlots(indexes, stacksToSend);
    }

    private int findPhantomSlot(IItemHandler handler, int handlerIndex) {
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);

            if (slot instanceof SlotPhantom phantom
                    && phantom.itemHandler == handler
                    && phantom.handlerIndex == handlerIndex) {
                return i;
            }
        }

        throw new IllegalArgumentException(
                "Couldn't find phantom slot for index "
                        + handlerIndex + " in " + getClass().getName()
        );
    }

    public void sendSetPhantomSlot(
            SlotPhantom slot,
            ItemStack stack
    ) {
        int index = slots.indexOf(slot);

        if (index < 0) {
            throw new IllegalArgumentException(
                    "Phantom slot does not belong to this menu."
            );
        }

        sendSetPhantomSlot(index, stack);
    }

    private void sendSetPhantomSlot(int phantomIndex, ItemStack stack) {
        sendMessage(NET_SET_PHANTOM, buffer -> {
            buffer.writeVarInt(phantomIndex);
            buffer.writeItem(stack);
        });
    }

    private void sendSetPhantomSlots(
            int[] indexes,
            List<ItemStack> stacksToSend
    ) {
        if (indexes.length != stacksToSend.size()) {
            throw new IllegalArgumentException(
                    "Phantom slot indexes and stacks have different sizes."
            );
        }

        if (indexes.length > 255) {
            throw new IllegalArgumentException(
                    "Cannot update more than 255 phantom slots at once."
            );
        }

        sendMessage(NET_SET_PHANTOM_MULTI, buffer -> {
            buffer.writeByte(indexes.length);

            for (int i = 0; i < indexes.length; i++) {
                buffer.writeVarInt(indexes[i]);
                buffer.writeItem(stacksToSend.get(i));
            }
        });
    }
}

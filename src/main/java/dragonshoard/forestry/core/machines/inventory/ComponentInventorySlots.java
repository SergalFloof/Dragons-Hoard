package dragonshoard.forestry.core.machines.inventory;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.binnie.core.util.NBTUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public class ComponentInventorySlots extends ComponentInventory
        implements IInventoryMachine, IInventorySlots {

    private static final String INVENTORY_KEY = "inventory";
    private static final String INDEX_KEY = "id";
    private static final float ACCEL = 0.05f;

    private final Map<Integer, InventorySlot> inventory;
    private final Map<Direction, int[]> slotsForFace;

    public ComponentInventorySlots(IMachine machine) {
        super(machine);
        this.inventory = new LinkedHashMap<>();
        this.slotsForFace = new LinkedHashMap<>();
    }

    @Override
    public int getContainerSize() {
        int size = 0;

        for (int index : this.inventory.keySet()) {
            size = Math.max(size, index + 1);
        }

        return size;
    }

    @Override
    public ItemStack getItem(int index) {
        InventorySlot slot = this.inventory.get(index);
        return slot != null ? slot.getItemStack() : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int index, int amount) {
        InventorySlot slot = getInternalSlot(index);
        ItemStack stack = slot.decrStackSize(amount);

        if (!stack.isEmpty()) {
            this.setChanged();
        }

        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        InventorySlot slot = getInternalSlot(index);

        if (slot.isFake()) {
            return ItemStack.EMPTY;
        }

        ItemStack content = slot.getItemStack();
        slot.setContent(ItemStack.EMPTY);
        this.setChanged();

        return content;
    }

    @Override
    public void setItem(int index, ItemStack itemStack) {
        InventorySlot slot = getInternalSlot(index);

        if (!slot.isFake() && (itemStack.isEmpty() || slot.isValid(itemStack))) {
            slot.setContent(itemStack);
            this.setChanged();
        }
    }

    @Override
    public boolean isEmpty() {
        for (InventorySlot slot : this.inventory.values()) {
            if (!slot.getItemStack().isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void setChanged() {
        super.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void startOpen(Player player) {
    }

    @Override
    public void stopOpen(Player player) {
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack itemStack) {
        InventorySlot slot = this.getSlot(index);
        return slot != null && slot.isValid(itemStack) && !slot.isReadOnly();
    }

    @Override
    public void clearContent() {
        for (InventorySlot slot : this.inventory.values()) {
            slot.setContent(ItemStack.EMPTY);
        }

        this.setChanged();
    }

    @Override
    public void readFromNBT(CompoundTag compound) {
        super.readFromNBT(compound);

        NBTUtil.readFromList(compound, INVENTORY_KEY, slotNBT -> {
            int index = slotNBT.getInt(INDEX_KEY);
            InventorySlot slot = getInternalSlot(index);
            slot.readFromNBT(slotNBT);
        });

        this.setChanged();
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag compound) {
        compound = super.writeToNBT(compound);

        NBTUtil.writeToList(compound, INVENTORY_KEY, inventory, (index, slot) -> {
            CompoundTag slotTag = new CompoundTag();
            slotTag.putInt(INDEX_KEY, index);
            slot.writeToNBT(slotTag);
            return slotTag;
        });

        return compound;
    }

    public final InventorySlot addSlot(int index, ResourceLocation unlocLocation) {
        InventorySlot slot = new InventorySlot(index, unlocLocation);
        this.inventory.put(index, slot);
        this.slotsForFace.clear();
        return slot;
    }

    /**
     * @deprecated Use {@link #addSlot(int, ResourceLocation)}.
     */
    @Deprecated
    public final InventorySlot addSlot(int index, String unlocName) {
        ResourceLocation unlocLocation = new ResourceLocation(
                Constants.CORE_MOD_ID,
                "gui.slot." + unlocName
        );

        return addSlot(index, unlocLocation);
    }

    public final InventorySlot[] addSlotArray(
            int[] indexes,
            ResourceLocation unlocalizedName
    ) {
        return Arrays.stream(indexes)
                .mapToObj(index -> addSlot(index, unlocalizedName))
                .toArray(InventorySlot[]::new);
    }

    /**
     * @deprecated Use {@link #addSlotArray(int[], ResourceLocation)}.
     */
    @Deprecated
    public final InventorySlot[] addSlotArray(
            int[] indexes,
            String unlocalizedName
    ) {
        return Arrays.stream(indexes)
                .mapToObj(index -> addSlot(index, unlocalizedName))
                .toArray(InventorySlot[]::new);
    }

    @Override
    @Nullable
    public InventorySlot getSlot(int index) {
        return this.inventory.get(index);
    }

    private InventorySlot getInternalSlot(int index) {
        return inventory.getOrDefault(index, FakeSlot.INSTANCE);
    }

    private boolean isReadOnly(int slot) {
        InventorySlot inventorySlot = this.getSlot(slot);
        return inventorySlot == null || inventorySlot.isReadOnly();
    }

    @Override
    public void onDestruction() {
        IMachine machine = getMachine();
        Level world = machine.getWorld();

        if (world.isClientSide) {
            return;
        }

        RandomSource random = world.random;
        BlockPos pos = machine.getTileEntity().getBlockPos();

        for (InventorySlot slot : this.inventory.values()) {
            ItemStack stack = slot.getItemStack();

            if (slot.isRecipe() || stack.isEmpty()) {
                continue;
            }

            float xOffset = random.nextFloat() * 0.8f + 0.1f;
            float yOffset = random.nextFloat() * 0.8f + 0.1f;
            float zOffset = random.nextFloat() * 0.8f + 0.1f;

            ItemEntity entityItem = new ItemEntity(
                    world,
                    pos.getX() + xOffset,
                    pos.getY() + yOffset,
                    pos.getZ() + zOffset,
                    stack.copy()
            );

            entityItem.setDeltaMovement(
                    random.nextGaussian() * ACCEL,
                    random.nextGaussian() * ACCEL + 0.2f,
                    random.nextGaussian() * ACCEL
            );

            world.addFreshEntity(entityItem);
        }
    }

    @Override
    public int[] getSlotsForFace(Direction facing) {
        return slotsForFace.computeIfAbsent(facing, side ->
                inventory.values().stream()
                        .filter(slot -> slot.canInsert(side) || slot.canExtract(side))
                        .mapToInt(InventorySlot::getIndex)
                        .toArray()
        );
    }

    @Override
    public boolean canPlaceItemThroughFace(
            int index,
            ItemStack itemStack,
            Direction direction
    ) {
        if (!canPlaceItem(index, itemStack)) {
            return false;
        }

        InventorySlot slot = this.getSlot(index);
        return slot != null && slot.canInsert(direction);
    }

    @Override
    public boolean canTakeItemThroughFace(
            int index,
            ItemStack itemStack,
            Direction direction
    ) {
        InventorySlot slot = this.getSlot(index);
        return slot != null && slot.canExtract(direction);
    }
}
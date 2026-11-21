package dragonshoard.forestry.core.machines.errors;

import dragonshoard.binnie.core.gui.minecraft.ContainerCraftGUI;
import dragonshoard.binnie.core.gui.minecraft.CustomSlot;
import dragonshoard.binnie.core.machines.errors.CoreErrorCode;
import dragonshoard.binnie.core.machines.errors.EnumErrorType;
import dragonshoard.binnie.core.machines.errors.ErrorStateRegistry;
import dragonshoard.binnie.core.machines.errors.IErrorStateDefinition;
import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import dragonshoard.forestry.core.machines.inventory.SlotValidator;
import dragonshoard.forestry.core.machines.inventory.Validator;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class ErrorState implements INbtReadable, INbtWritable {

    private IErrorStateDefinition nameDefinition;
    private IErrorStateDefinition definition;
    private int[] data;
    private boolean itemError;
    private boolean tankError;
    private boolean powerError;

    public ErrorState(final IErrorStateDefinition definition) {
        this(definition, definition);
    }

    public ErrorState(final IErrorStateDefinition definition, final int[] data) {
        this(definition, definition, data);
    }

    public ErrorState(final IErrorStateDefinition definition, final int data) {
        this(definition, definition, new int[]{data});
    }

    public ErrorState(
            final IErrorStateDefinition nameDefinition,
            final IErrorStateDefinition definition
    ) {
        this(nameDefinition, definition, new int[0]);
    }

    public ErrorState(
            final IErrorStateDefinition nameDefinition,
            final IErrorStateDefinition definition,
            final int[] data
    ) {
        final EnumErrorType type = definition.getType();

        this.data = data;
        this.itemError = type.isItemError();
        this.tankError = type.isTankError();
        this.powerError = type.isPowerError();
        this.nameDefinition = nameDefinition;
        this.definition = definition;
    }

    public ErrorState(final CompoundTag tag) {
        this.data = new int[0];
        this.itemError = false;
        this.tankError = false;
        this.powerError = false;
        this.definition = CoreErrorCode.UNKNOWN;
        this.nameDefinition = CoreErrorCode.UNKNOWN;

        this.readFromNBT(tag);
    }

    @Override
    public String toString() {
        return this.nameDefinition.getName();
    }

    public String getTooltip() {
        return this.definition.getDescription();
    }

    public String getTooltip(final ContainerCraftGUI container) {
        final Collection<CustomSlot> slots = this.getCustomSlots(container);
        final Set<Validator<?>> validators = new HashSet<>();

        for (final CustomSlot slot : slots) {
            final InventorySlot inventorySlot = slot.getInventorySlot();

            if (inventorySlot != null) {
                final SlotValidator validator = inventorySlot.getValidator();

                if (validator != null) {
                    validators.add(validator);
                }
            }
        }

        return this.definition.getDescription(validators);
    }

    public int[] getData() {
        return this.data;
    }

    @Override
    public void readFromNBT(final CompoundTag tag) {
        this.nameDefinition = ErrorStateRegistry.getErrorState(tag.getString("name"));
        this.definition = ErrorStateRegistry.getErrorState(tag.getString("desc"));
        this.data = tag.getIntArray("data");
        this.itemError = tag.getBoolean("item");
        this.tankError = tag.getBoolean("tank");
        this.powerError = tag.getBoolean("power");
    }

    @Override
    public CompoundTag writeToNBT(final CompoundTag tag) {
        tag.putString("name", this.nameDefinition.getUID());
        tag.putString("desc", this.definition.getUID());
        tag.putIntArray("data", this.data);

        if (this.isItemError()) {
            tag.putBoolean("item", true);
        }

        if (this.isTankError()) {
            tag.putBoolean("tank", true);
        }

        if (this.isPowerError()) {
            tag.putBoolean("power", true);
        }

        return tag;
    }

    public boolean isItemError() {
        return this.itemError;
    }

    public boolean isTankError() {
        return this.tankError;
    }

    public boolean isPowerError() {
        return this.powerError;
    }

    public Collection<CustomSlot> getCustomSlots(final ContainerCraftGUI container) {
        final Collection<CustomSlot> slots = new ArrayList<>();

        if (this.isItemError()) {
            final IntSet slotNumbers = new IntArraySet(this.getData());

            for (final CustomSlot slot : container.getCustomSlots()) {
                if (!(slot.container instanceof Inventory)
                        && slotNumbers.contains(slot.getSlotIndex())) {
                    slots.add(slot);
                }
            }
        }

        return slots;
    }
}
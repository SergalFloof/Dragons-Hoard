package dragonshoard.arboretum.core.gui;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

public class Tooltip {

    public static final String NBT_SEPARATOR = "~~~";
    public static final String NBT_TYPE_KEY = "nbt-type";

    public static final byte TYPE_ITEM = 105;
    public static final byte TYPE_FLUID = 102;

    private int maxWidth;
    private final List<String> tooltip;
    private ITooltipType type;
    private ItemStack itemStack = ItemStack.EMPTY;

    public Tooltip() {
        this.tooltip = new ArrayList<>();
        this.type = Type.STANDARD;
        this.maxWidth = 256;
    }

    /**
     * Gets the itemStack seen by tooltip event handlers.
     */
    public ItemStack getItemStack() {
        return itemStack;
    }

    /**
     * Sets the itemStack seen by tooltip event handlers.
     */
    public void setItemStack(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    public void add(String string) {
        this.tooltip.add(string);
    }

    public void add(List<String> list) {
        this.tooltip.addAll(list);
    }

    public List<String> getList() {
        return this.tooltip;
    }

    public boolean exists() {
        return !this.tooltip.isEmpty();
    }

    public void setMaxWidth(int width) {
        this.maxWidth = width;
    }

    public ITooltipType getType() {
        return this.type;
    }

    public void setType(ITooltipType type) {
        this.type = type;
    }

    /**
     * Adds a tooltip that also displays an item stack directly.
     */
    public void add(ItemStack itemStack, String string) {
        CompoundTag nbt = new CompoundTag();
        itemStack.save(nbt);
        nbt.putByte(NBT_TYPE_KEY, TYPE_ITEM);

        this.add(NBT_SEPARATOR + nbt + NBT_SEPARATOR + string);
    }

    /**
     * Adds a tooltip that also displays a fluid stack directly.
     */
    public void add(FluidStack fluidStack, String string) {
        CompoundTag nbt = new CompoundTag();
        fluidStack.writeToNBT(nbt);
        nbt.putByte(NBT_TYPE_KEY, TYPE_FLUID);

        this.add(NBT_SEPARATOR + nbt + NBT_SEPARATOR + string);
    }

    public int getMaxWidth() {
        return maxWidth;
    }

    public enum Type implements ITooltipType {
        STANDARD,
        HELP,
        INFORMATION,
        USER,
        POWER
    }

    public interface ITooltipType {
    }
}
package dragonshoard.arboretum.core.machines.power;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public enum PowerSystem {

    MJ(100.0),
    RF(10.0),
    EU(40.0);

    private final double conversion;

    PowerSystem(double conversion) {
        this.conversion = conversion;
    }

    public static PowerSystem get(int index) {
        return values()[Math.floorMod(index, values().length)];
    }

    public double convertTo(int value) {
        return value / this.conversion;
    }

    public int convertFrom(double value) {
        return (int) (value * this.conversion);
    }

    public String getUnitName() {
        return this.name();
    }

    public ItemStack saveTo(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putByte("power-system", (byte) this.ordinal());
        return stack;
    }
}
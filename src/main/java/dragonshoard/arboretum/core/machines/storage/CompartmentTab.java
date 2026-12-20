package dragonshoard.arboretum.core.machines.storage;

import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.core.gui.minecraft.EnumColor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class CompartmentTab implements INbtWritable {

    private String name;
    private ItemStack icon;
    private EnumColor color;
    private final int id;

    public CompartmentTab(int id) {
        this.name = "";
        this.icon = new ItemStack(Items.PAPER);
        this.color = EnumColor.WHITE;
        this.id = id;
    }

    public CompartmentTab(CompoundTag nbt) {
        this.name = nbt.getString("name");
        this.icon = ItemStack.of(nbt.getCompound("icon"));

        int colorId = Byte.toUnsignedInt(nbt.getByte("color"));
        EnumColor[] colors = EnumColor.values();
        this.color = colorId < colors.length ? colors[colorId] : EnumColor.WHITE;

        this.id = Byte.toUnsignedInt(nbt.getByte("id"));
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        nbt.putString("name", this.name);

        CompoundTag iconTag = new CompoundTag();
        this.icon.save(iconTag);
        nbt.put("icon", iconTag);

        nbt.putByte("color", (byte) this.color.ordinal());
        nbt.putByte("id", (byte) this.id);

        return nbt;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ItemStack getIcon() {
        return this.icon;
    }

    public void setIcon(ItemStack icon) {
        this.icon = icon;
    }

    public EnumColor getColor() {
        return this.color;
    }

    public void setColor(EnumColor color) {
        this.color = color;
    }

    public int getId() {
        return this.id;
    }
}
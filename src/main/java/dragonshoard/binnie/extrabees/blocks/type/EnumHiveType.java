
package dragonshoard.binnie.extrabees.blocks.type;

import dragonshoard.forestry.api.apiculture.IHiveDrop;
import net.minecraft.util.StringRepresentable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public enum EnumHiveType implements StringRepresentable {
    WATER,
    ROCK,
    NETHER,
    MARBLE;

    private final List<IHiveDrop> drops;

    EnumHiveType() {
        this.drops = new ArrayList<>();
    }

    public void addDrops(IHiveDrop... drops) {
        this.drops.addAll(Arrays.asList(drops));
    }

    public List<IHiveDrop> getDrops() {
        return drops;
    }

    public int getMeta() {
        return ordinal();
    }

    public static EnumHiveType getHiveTypeForMeta(int meta) {
        if (meta < 0 || meta >= values().length) {
            return ROCK;
        }

        return values()[meta];
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase();
    }
}

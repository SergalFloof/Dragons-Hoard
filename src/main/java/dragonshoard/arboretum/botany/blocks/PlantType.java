package dragonshoard.arboretum.botany.blocks;



import dragonshoard.arboretum.botany.modules.ModuleGardening;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;

public enum PlantType implements StringRepresentable {

    WEEDS("weeds", true),
    WEEDS_LONG("weeds_long", true),
    WEEDS_VERY_LONG("weeds_very_long", true),
    DEAD_FLOWER("dead_flower"),
    DECAYING_FLOWER("decaying_flower");

    private final String name;
    private final boolean isWeed;

    PlantType(String name) {
        this(name, false);
    }

    PlantType(String name, boolean isWeed) {
        this.name = name;
        this.isWeed = isWeed;
    }

    public static PlantType getType(int meta) {
        if (meta < 0) {
            meta = 0;
        } else if (meta >= values().length) {
            meta = values().length - 1;
        }

        return values()[meta];
    }

    public ItemStack get() {
        ItemStack stack = new ItemStack(ModuleGardening.plant);
        stack.getOrCreateTag().putInt("PlantType", ordinal());
        return stack;
    }

    public boolean isWeed() {
        return isWeed;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
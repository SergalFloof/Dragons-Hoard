
package dragonshoard.binnie.extratrees.carpentry;

import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.design.IDesignMaterial;
import dragonshoard.forestry.botany.registration.BotanyBlockRegistration;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

public class GlassType implements IDesignMaterial {

    private static final Map<Integer, GlassType> TYPES = new LinkedHashMap<>();

    private static final Block[] VANILLA_STAINED_GLASS = {
        Blocks.WHITE_STAINED_GLASS,
        Blocks.ORANGE_STAINED_GLASS,
        Blocks.MAGENTA_STAINED_GLASS,
        Blocks.LIGHT_BLUE_STAINED_GLASS,
        Blocks.YELLOW_STAINED_GLASS,
        Blocks.LIME_STAINED_GLASS,
        Blocks.PINK_STAINED_GLASS,
        Blocks.GRAY_STAINED_GLASS,
        Blocks.LIGHT_GRAY_STAINED_GLASS,
        Blocks.CYAN_STAINED_GLASS,
        Blocks.PURPLE_STAINED_GLASS,
        Blocks.BLUE_STAINED_GLASS,
        Blocks.BROWN_STAINED_GLASS,
        Blocks.GREEN_STAINED_GLASS,
        Blocks.RED_STAINED_GLASS,
        Blocks.BLACK_STAINED_GLASS
    };

    static {
        for (StandardColor color : StandardColor.values()) {
            TYPES.put(
                color.ordinal(),
                new GlassType(color.ordinal(), color.name, color.colour)
            );
        }

        for (EnumFlowerColor color : EnumFlowerColor.values()) {
            int id = 128 + color.ordinal();

            TYPES.put(
                id,
                new GlassType(
                    id,
                    color.getFlowerColorAllele().getColorName(),
                    color.getFlowerColorAllele().getColor(false)
                )
            );
        }
    }

    private final String name;
    private final int colour;
    private final int id;

    private GlassType(int id, String name, int colour) {
        this.id = id;
        this.name = name;
        this.colour = colour;
    }

    public static int getIndex(IDesignMaterial material) {
        for (Map.Entry<Integer, GlassType> entry : TYPES.entrySet()) {
            if (entry.getValue() == material) {
                return entry.getKey();
            }
        }

        return 0;
    }

    @Nullable
    public static IDesignMaterial get(int id) {
        return TYPES.get(id);
    }

    @Nullable
    public static IDesignMaterial get(ItemStack stack) {
        for (GlassType type : TYPES.values()) {
            ItemStack materialStack = type.getStack();

            if (!materialStack.isEmpty()
                && ItemStack.isSameItem(stack, materialStack)
                && TileEntityMetadata.getItemDamage(stack)
                    == TileEntityMetadata.getItemDamage(materialStack)) {
                return type;
            }
        }

        return null;
    }

    @Override
    public ItemStack getStack() {
        if (this.id < 128) {
            if (this.id >= 0 && this.id < VANILLA_STAINED_GLASS.length) {
                return new ItemStack(VANILLA_STAINED_GLASS[this.id]);
            }

            return ItemStack.EMPTY;
        }

        Block stainedGlass = BotanyBlockRegistration.STAINED_GLASS.get();

        return TileEntityMetadata.getItemStack(
            stainedGlass,
            this.id - 128
        );
    }

    @Override
    public ItemStack getStack(boolean fireproof) {
        return getStack();
    }

    @Override
    public String getDesignMaterialName() {
        return this.name;
    }

    @Override
    public int getColour() {
        return this.colour;
    }

    private enum StandardColor {
        White("White", 16777215),
        Orange("Orange", 14188339),
        Magenta("Magenta", 11685080),
        LightBlue("Light Blue", 6724056),
        Yellow("Yellow", 15066419),
        Lime("Lime", 8375321),
        Pink("Pink", 15892389),
        Gray("Gray", 5000268),
        LightGray("Light Gray", 10066329),
        Cyan("Cyan", 5013401),
        Purple("Purple", 8339378),
        Blue("Blue", 3361970),
        Brown("Brown", 6704179),
        Green("Green", 6717235),
        Red("Red", 10040115),
        Black("Black", 1644825);

        private final String name;
        private final int colour;

        StandardColor(String name, int colour) {
            this.name = name;
            this.colour = colour;
        }
    }
}

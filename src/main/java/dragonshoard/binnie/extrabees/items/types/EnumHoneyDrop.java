
package dragonshoard.binnie.extrabees.items.types;

import java.util.Locale;

import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.config.Constants;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public enum EnumHoneyDrop implements IEBEnumItem {

    ENERGY(10242418, 14905713, ""),
    ACID(4961601, 4841020, ""),
    POISON(13698745, 16712674, ""),
    APPLE(13062738, 13183530, "juice"),
    CITRUS,
    ICE(11462882, 9895925, ""),
    MILK(14737632, 16777215, "milk"),
    SEED(8176242, 12762791, "seedoil"),
    ALCOHOL(14411853, 10872909, "short.mead"),
    FRUIT,
    VEGETABLE,
    PUMPKIN,
    MELON,
    RED(13388876, 16711680, "for.honey"),
    YELLOW(15066419, 16768256, "for.honey"),
    BLUE(10072818, 8959, "for.honey"),
    GREEN(6717235, 39168, "for.honey"),
    BLACK(1644825, 5723991, "for.honey"),
    WHITE(14079702, 16777215, "for.honey"),
    BROWN(8349260, 6042895, "for.honey"),
    ORANGE(15905331, 16751872, "for.honey"),
    CYAN(5020082, 65509, "for.honey"),
    PURPLE(11691749, 11403519, "for.honey"),
    GRAY(5000268, 12237498, "for.honey"),
    LIGHTBLUE(10072818, 40447, "for.honey"),
    PINK(15905484, 16744671, "for.honey"),
    LIMEGREEN(8375321, 65288, "for.honey"),
    MAGENTA(15040472, 16711884, "for.honey"),
    LIGHTGRAY(10066329, 13224393, "for.honey");

    private final int primaryColor;
    private final int secondaryColor;
    private final String liquidName;

    private ItemStack remnant;
    private boolean isActive = true;

    EnumHoneyDrop() {
        this(16777215, 16777215, "");
        this.isActive = false;
    }

    EnumHoneyDrop(int primaryColor, int secondaryColor, String liquidName) {
        this.remnant = ItemStack.EMPTY;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.liquidName = liquidName;
    }

    public static EnumHoneyDrop get(final ItemStack itemStack) {
        int damage = itemStack.getDamageValue();

        if (damage >= 0 && damage < values().length) {
            return values()[damage];
        }

        return values()[0];
    }

    public void addRemnant(final ItemStack stack) {
        this.remnant = stack.copy();
    }

    public void addRecipe() {
        if (this.liquidName.isEmpty()) {
            return;
        }

        ResourceLocation fluidId = new ResourceLocation(
                Constants.MOD_ID,
                this.liquidName
        );

        var fluid = ForgeRegistries.FLUIDS.getValue(fluidId);

        if (fluid == null || fluid == Fluids.EMPTY) {
            return;
        }

        FluidStack liquid = new FluidStack(fluid, 200);

        RecipeManagers.squeezerManager.addRecipe(
                10,
                this.get(1),
                liquid,
                this.getRemnant(),
                100
        );
    }

    @Override
    public boolean isActive() {
        return this.isActive;
    }

    @Override
    public ItemStack get(final int amount) {
        ItemStack stack = new ItemStack(ModuleCore.honeyDrop, amount);
        stack.setDamageValue(this.ordinal());
        return stack;
    }

    @Override
    public String getName(final ItemStack itemStack) {
        return Translator.translateToLocal(
                "extrabees.item.honeydrop."
                        + this.name().toLowerCase(Locale.ROOT)
        );
    }

    public int getSpriteColour(int renderPass) {
        if (renderPass == 0) {
            return this.primaryColor;
        }

        if (renderPass == 1) {
            return this.secondaryColor;
        }

        return 0xFFFFFF;
    }

    public String getLiquidName() {
        return this.liquidName;
    }

    public ItemStack getRemnant() {
        return this.remnant;
    }
}

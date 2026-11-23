
package dragonshoard.binnie.extrabees.items.types;

import java.util.Locale;

import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.binnie.extrabees.utils.Utils;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;

public enum EnumPropolis implements IEBEnumItem {

    WATER(2405321, 12762791, "Water"),
    OIL(1519411, 12762791, "oil"),
    FUEL(10718482, 12762791, "fuel"),
    MILK,
    FRUIT,
    SEED,
    ALCOHOL,
    CREOSOTE(8877313, 12428819, "creosote"),
    GLACIAL,
    PEAT;

    private final int primaryColor;
    private final int secondaryColor;
    private final String liquidName;
    private boolean active;

    EnumPropolis() {
        this(16777215, 16777215, "");
        this.active = false;
    }

    EnumPropolis(
            final int primaryColor,
            final int secondaryColor,
            final String liquidName) {
        this.active = true;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.liquidName = liquidName;
    }

    public static EnumPropolis get(final ItemStack itemStack) {
        final int index = itemStack.getDamageValue();

        if (index >= 0 && index < values().length) {
            return values()[index];
        }

        return values()[0];
    }

    public void addRecipe() {
        final FluidStack liquid = Utils.getFluidFromName(this.liquidName, 500);

        if (liquid != null) {
            RecipeManagers.squeezerManager.addRecipe(
                    20,
                    this.get(1),
                    liquid,
                    ItemStack.EMPTY,
                    0
            );
        }
    }

    public int getSpriteColour(final int renderPass) {
        if (renderPass == 0) {
            return this.primaryColor;
        }

        if (renderPass == 1) {
            return this.secondaryColor;
        }

        return 0xffffff;
    }

    @Override
    public boolean isActive() {
        return this.active
                && Utils.getFluidFromName(this.liquidName, 100) != null;
    }

    @Override
    public ItemStack get(final int amount) {
        final ItemStack stack = new ItemStack(ModuleCore.propolis, amount);
        stack.setDamageValue(this.ordinal());
        return stack;
    }

    @Override
    public String getName(final ItemStack itemStack) {
        return Translator.translateToLocal(
                "extrabees.item.propolis."
                        + this.name().toLowerCase(Locale.ROOT)
        );
    }
}

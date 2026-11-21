
package dragonshoard.forestry.core.items;

import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;

import javax.annotation.Nullable;
import java.util.Locale;

public enum EnumContainerType {

    GLASS,
    JAR,
    CAN,
    CAPSULE,
    REFRACTORY,
    CYLINDER;

    private final String name;

    @Nullable
    private Item item;

    @Nullable
    private ItemStack emptyItem;

    EnumContainerType() {
        this.name = name().toLowerCase(Locale.ROOT).replace('_', '.');
    }

    public static EnumContainerType[] getBinnieContainers() {
        return new EnumContainerType[]{GLASS, CYLINDER};
    }

    public String getName() {
        return name;
    }

    public int getMaxStackSize() {
        return 16;
    }

    public String getDisplayName() {
        return Translator.translateToLocal("binniecore.item.container." + getName());
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public void setEmptyItem(ItemStack stack) {
        this.emptyItem = stack.copy();
    }

    public ItemStack get(int amount) {
        if (item == null) {
            throw new IllegalArgumentException(
                    "Null container item: " + this
            );
        }

        return new ItemStack(item, amount);
    }

    public ItemStack getEmpty() {
        if (this == GLASS || this == CYLINDER) {
            if (item == null) {
                throw new IllegalArgumentException(
                        "Null container item: " + this
                );
            }

            return new ItemStack(item);
        }

        if (emptyItem == null || emptyItem.isEmpty()) {
            throw new IllegalStateException(
                    "Empty container item has not been registered for: " + this
            );
        }

        return emptyItem.copy();
    }

    public ItemStack getFilled(Fluid fluid) {
        ItemStack stack = getEmpty();

        IFluidHandler fluidHandler =
                FluidUtil.getFluidHandler(stack).orElse(null);

        if (fluidHandler != null) {
            int filled = fluidHandler.fill(
                    new FluidStack(fluid, Integer.MAX_VALUE),
                    IFluidHandler.FluidAction.EXECUTE
            );

            if (filled > 0) {
                return stack;
            }
        }

        throw new IllegalStateException(
                "Could not fill fluid handler for container: " + this
        );
    }
}

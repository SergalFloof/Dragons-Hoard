package dragonshoard.binnie.core.liquid;

import dragonshoard.binnie.core.util.I18N;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;

import javax.annotation.Nullable;
import java.util.Locale;

public enum FluidContainerType {

    CAPSULE,
    REFRACTORY,
    CAN,
    GLASS,
    CYLINDER;

    @Nullable
    private ItemFluidContainer item;

    @Nullable
    private ItemStack emptyItem;

    public static FluidContainerType[] getBinnieContainers() {
        return new FluidContainerType[]{GLASS, CYLINDER};
    }

    public int getMaxStackSize() {
        return 16;
    }

    public String getName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String getDisplayName() {
        return I18N.localise("binniecore.item.container." + getName());
    }

    public void setItem(ItemFluidContainer item) {
        this.item = item;
    }

    public void setEmptyItem(ItemStack stack) {
        this.emptyItem = stack.copy();
    }

    public ItemStack get(int amount) {
        if (item == null) {
            throw new IllegalArgumentException("Null container item: " + this);
        }

        return new ItemStack(item, amount);
    }

    public ItemStack getEmpty() {
        if (this == GLASS || this == CYLINDER) {
            if (item == null) {
                throw new IllegalArgumentException("Null container item: " + this);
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
        IFluidHandler fluidHandler = FluidUtil.getFluidHandler(stack).orElse(null);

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
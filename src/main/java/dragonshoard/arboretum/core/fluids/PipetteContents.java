
package dragonshoard.arboretum.core.fluids;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidUtil;

public class PipetteContents {

    private final FluidStack contents;

    @Nullable
    public static PipetteContents create(ItemStack itemStack) {
        FluidStack contents = FluidUtil.getFluidContained(itemStack).orElse(FluidStack.EMPTY);

        if (contents.isEmpty()) {
            return null;
        }

        return new PipetteContents(contents);
    }

    public PipetteContents(FluidStack contents) {
        this.contents = contents;
    }

    public FluidStack getContents() {
        return contents;
    }

    public boolean isFull() {
        return contents.getAmount() >= FluidType.BUCKET_VOLUME;
    }

    public void addTooltip(List<Component> tooltip) {
        Component fluidName = contents.getDisplayName();

        tooltip.add(Component.literal(
                fluidName.getString() + " (" + contents.getAmount() + " mB)"
        ));
    }
}

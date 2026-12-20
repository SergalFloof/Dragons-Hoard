
package dragonshoard.arboretum.core.items;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IToolPipette;
import dragonshoard.arboretum.core.fluids.PipetteContents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;

public class ItemPipette extends ItemForestry implements IToolPipette {


    public ItemPipette() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public boolean canPipette(ItemStack itemStack) {
        PipetteContents contained = PipetteContents.create(itemStack);
        return contained == null || !contained.isFull();
    }

    @Override
    public void appendHoverText(
            ItemStack itemStack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(itemStack, level, tooltip, flag);

        PipetteContents contained = PipetteContents.create(itemStack);
        if (contained != null) {
            contained.addTooltip(tooltip);
        }
    }

    /* Models */



    @Override
    public ICapabilityProvider initCapabilities(
            ItemStack stack,
            @Nullable net.minecraft.nbt.CompoundTag nbt
    ) {
        return new FluidHandlerItemStack(stack, FluidType.BUCKET_VOLUME);
    }
}

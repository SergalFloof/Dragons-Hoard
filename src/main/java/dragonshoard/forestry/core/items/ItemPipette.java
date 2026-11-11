
package dragonshoard.forestry.core.items;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.IToolPipette;
import dragonshoard.forestry.core.fluids.PipetteContents;

public class ItemPipette extends ItemForestry implements IToolPipette, IItemModelRegister {

    private static final ResourceLocation FILLED_PROPERTY =
            new ResourceLocation("forestry", "filled");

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
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0, "pipette");

        ItemProperties.register(
                item,
                FILLED_PROPERTY,
                (stack, level, entity, seed) ->
                        FluidUtil.getFluidContained(stack)
                                .filter(fluid -> !fluid.isEmpty())
                                .map(fluid -> 1.0F)
                                .orElse(0.0F)
        );
    }

    @Override
    public ICapabilityProvider initCapabilities(
            ItemStack stack,
            @Nullable net.minecraft.nbt.CompoundTag nbt
    ) {
        return new FluidHandlerItemStack(stack, FluidType.BUCKET_VOLUME);
    }
}

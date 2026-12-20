
package dragonshoard.arboretum.storage.items;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.arboretum.core.items.ItemForestry;
import dragonshoard.core.util.CoreItemStackUtil;

public class ItemCrated extends ItemForestry implements IColoredItem {

    private final ItemStack contained;

    @Nullable
    private final String oreDictName;

    public ItemCrated(ItemStack contained, @Nullable String oreDictName) {
        this.contained = contained.copy();
        this.oreDictName = oreDictName;
    }

    public ItemStack getContained() {
        return contained.copy();
    }

    @Nullable
    public String getOreDictName() {
        return oreDictName;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand) {

        ItemStack heldItem = player.getItemInHand(hand);

        if (contained.isEmpty() || heldItem.isEmpty()) {
            return InteractionResultHolder.pass(heldItem);
        }

        if (!level.isClientSide) {
            heldItem.shrink(1);

            ItemStack dropStack = contained.copy();
            dropStack.setCount(9);

            CoreItemStackUtil.dropItemStackAsEntity(
                    dropStack,
                    level,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    40
            );
        }

        return InteractionResultHolder.sidedSuccess(
                heldItem,
                level.isClientSide
        );
    }

    @Override
    public Component getName(ItemStack stack) {
        if (contained.isEmpty()) {
            return Component.translatable("item.dragonshoard.arboretum.crate");
        }

        return Component.translatable(
                "for.item.crated.grammar",
                contained.getHoverName()
        );
    }

    

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        if (contained.isEmpty() || tintIndex == 100) {
            return -1;
        }

        ItemColors colors = Minecraft.getInstance().getItemColors();
        return colors.getColor(contained, tintIndex);
    }
}

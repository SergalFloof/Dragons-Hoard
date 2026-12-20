package dragonshoard.arboretum.core.items;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemAssemblyKit extends ItemForestry {

    private final ItemStack assembled;

    public ItemAssemblyKit(ItemStack assembled) {
        super(new Item.Properties().stacksTo(24));
        this.assembled = assembled.copy();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand) {

        ItemStack heldItem = player.getItemInHand(hand);

        if (!level.isClientSide) {
            ItemStack result = assembled.copy();

            if (!result.isEmpty()) {
                ItemEntity entity = new ItemEntity(
                        level,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        result
                );

                level.addFreshEntity(entity);
            }

            heldItem.shrink(1);
        }

        return InteractionResultHolder.sidedSuccess(
                heldItem,
                level.isClientSide
        );
    }
}
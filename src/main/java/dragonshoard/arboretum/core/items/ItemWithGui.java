package dragonshoard.arboretum.core.items;

import dragonshoard.arboretum.core.gui.GuiHandler;
import dragonshoard.arboretum.core.gui.IGuiHandlerItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class ItemWithGui extends ItemForestry implements IGuiHandlerItem {

    protected ItemWithGui() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            GuiHandler.openGui(player, this, 0);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

}
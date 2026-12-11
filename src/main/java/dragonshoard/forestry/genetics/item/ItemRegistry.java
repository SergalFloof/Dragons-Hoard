
package dragonshoard.forestry.genetics.item;

import dragonshoard.forestry.api.core.gui.IGuiItem;
import dragonshoard.forestry.core.items.ItemCore;
import dragonshoard.forestry.genetics.Genetics;
import dragonshoard.forestry.genetics.core.GeneticsGUI;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemRegistry extends ItemCore implements IGuiItem {

    public ItemRegistry() {
        super("registry");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        openGuiOnRightClick(stack, level, player);

        return InteractionResultHolder.sidedSuccess(
                stack,
                level.isClientSide
        );
    }

    @Override
    public void openGuiOnRightClick(
            ItemStack itemStack,
            Level world,
            Player player
    ) {
        if (!world.isClientSide) {
            Genetics.proxy.openGui(
                    GeneticsGUI.REGISTRY,
                    player,
                    player.blockPosition()
            );
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.forestry.registry");
    }
}

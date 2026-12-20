package dragonshoard.computers.shared.media.inventory;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public class ContainerHeldItem extends AbstractContainerMenu
{
    private final ItemStack m_stack;
    private final InteractionHand m_hand;

    public ContainerHeldItem(Player player, InteractionHand hand)
    {
        super(null, 0);

        m_hand = hand;
        m_stack = player.getItemInHand(hand).copy();
    }

    @Nonnull
    public ItemStack getStack()
    {
        return m_stack;
    }
    
    @Override
    @Nonnull
    public ItemStack quickMoveStack(@Nonnull Player player, int index)
    {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@Nonnull Player player)
    {
        if (player != null && player.isAlive())
        {
            ItemStack stack = player.getItemInHand(m_hand);

            if (stack == m_stack ||
                (!stack.isEmpty() && !m_stack.isEmpty() && stack.getItem() == m_stack.getItem()))
            {
                return true;
            }
        }

        return false;
    }
}
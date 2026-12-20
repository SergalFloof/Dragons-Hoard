package dragonshoard.computers.shared.pocket.inventory;

import dragonshoard.computers.shared.computer.core.ClientComputer;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.computer.core.IContainerComputer;
import dragonshoard.computers.shared.computer.core.IComputer;
import dragonshoard.computers.shared.pocket.items.ItemPocketComputer;
import dragonshoard.computers.shared.registry.ItemRegistration;
import dragonshoard.computers.shared.registry.MenuRegistration;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class ContainerPocketComputer extends AbstractContainerMenu
    implements IContainerComputer
{
    private final Player player;
    private final InteractionHand hand;
    private boolean requestedComputerState;

    public ContainerPocketComputer(
        MenuType<?> menuType,
        int containerId,
        Inventory inventory,
        InteractionHand hand
    )
    {
        super(menuType, containerId);
        this.player = inventory.player;
        this.hand = hand;
    }

    public ContainerPocketComputer(
        int containerId,
        Inventory inventory,
        FriendlyByteBuf data
    )
    {
        this(
            MenuRegistration.POCKET_COMPUTER.get(),
            containerId,
            inventory,
            data.readEnum(InteractionHand.class)
        );
    }

    public ComputerFamily getFamily()
    {
        ItemStack stack = getPocketStack();

        return stack.isEmpty()
            ? ComputerFamily.Normal
            : ItemRegistration.POCKET_COMPUTER.get().getFamily(stack);
    }

    @Nullable
    @Override
    public IComputer getComputer()
    {
        ItemStack stack = getPocketStack();

        if (stack.isEmpty())
        {
            return null;
        }

        ItemPocketComputer item = ItemRegistration.POCKET_COMPUTER.get();

        if (player.level().isClientSide)
        {
            ClientComputer computer = item.createClientComputer(stack);

            if (computer != null && !requestedComputerState)
            {
                requestedComputerState = true;
                computer.requestState();
            }

            return computer;
        }

        return item.getServerComputer(stack);
    }

    private ItemStack getPocketStack()
    {
        ItemStack stack = player.getItemInHand(hand);

        return stack.getItem() == ItemRegistration.POCKET_COMPUTER.get()
            ? stack
            : ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player)
    {
        ItemStack stack = player.getItemInHand(hand);

        return player.isAlive()
            && stack.getItem() == ItemRegistration.POCKET_COMPUTER.get();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index)
    {
        return ItemStack.EMPTY;
    }
}

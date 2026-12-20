package dragonshoard.computers.shared.computer.inventory;

import dragonshoard.computers.shared.computer.blocks.TileComputer;
import dragonshoard.computers.shared.computer.core.IComputer;
import dragonshoard.computers.shared.computer.core.ClientComputer;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.computer.core.IContainerComputer;
import dragonshoard.computers.shared.registry.MenuRegistration;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class ContainerComputer extends AbstractContainerMenu
    implements IContainerComputer
{
    private final TileComputer computer;
    private boolean requestedTileUpdate;
    private boolean requestedComputerState;

    public ContainerComputer(
        @Nullable MenuType<?> menuType,
        int containerId,
        TileComputer computer)
    {
        super(menuType, containerId);
        this.computer = computer;
    }

    public ContainerComputer(
        int containerId,
        Inventory inventory,
        FriendlyByteBuf data
    )
    {
        this(
            MenuRegistration.COMPUTER.get(),
            containerId,
            findComputer(inventory, data.readBlockPos())
        );
    }

    private static TileComputer findComputer(Inventory inventory, BlockPos pos)
    {
        BlockEntity blockEntity = inventory.player.level().getBlockEntity(pos);

        if (blockEntity instanceof TileComputer computer)
        {
            return computer;
        }

        throw new IllegalStateException(
            "Computer menu opened without a computer block entity at " + pos
        );
    }

    public ComputerFamily getFamily()
    {
        return computer.getFamily();
    }

    @Override
    public boolean stillValid(Player player)
    {
    	return computer.isUsable(player, false);
    }

    @Nullable
    @Override
    public IComputer getComputer()
    {
        IComputer current = computer.createComputer();

        if (current == null)
        {
            // Some newly placed computers do not receive their block-entity
            // update before the menu opens. Ask the server for the runtime ID
            // so the client can create the matching ClientComputer.
            if (!requestedTileUpdate)
            {
                requestedTileUpdate = true;
                computer.requestTileEntityUpdate();
            }

            return null;
        }

        if (current instanceof ClientComputer clientComputer
            && !requestedComputerState)
        {
            // Request the terminal once after the client has a valid runtime ID.
            requestedComputerState = true;
            clientComputer.requestState();
        }

        return current;
    }
    
    @Override
    public ItemStack quickMoveStack(Player player, int index)
    {
        return ItemStack.EMPTY;
    }
}
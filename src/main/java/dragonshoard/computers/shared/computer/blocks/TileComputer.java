package dragonshoard.computers.shared.computer.blocks;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.computer.core.ServerComputer;
import dragonshoard.computers.shared.computer.items.ComputerItemFactory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.network.NetworkHooks;
import dragonshoard.computers.shared.computer.inventory.ContainerComputer;
import dragonshoard.computers.shared.registry.MenuRegistration;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;

import javax.annotation.Nullable;

public class TileComputer extends TileComputerBase
{
    public TileComputer(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);
    }

    @Override
    protected ServerComputer createComputer(int instanceID, int id)
    {
        Level level = getLevel();

        if (level == null)
        {
            return null;
        }

        ServerComputer computer = new ServerComputer(
            level,
            id,
            getLabel(),
            instanceID,
            getFamily(),
            DragonsComputers.terminalWidth_computer,
            DragonsComputers.terminalHeight_computer
        );

        computer.setPosition(getBlockPos());
        return computer;
    }

    @Override
    public void getDroppedItems(List<ItemStack> drops, boolean creative)
    {
        if (!creative)
        {
            drops.add(ComputerItemFactory.create(this));
        }
    }

    @Override
    @Nullable
    public ItemStack getPickedItem()
    {
        return ComputerItemFactory.create(this);
    }

    public void openGUI(Player player)
    {
        if (level == null || level.isClientSide
            || !(player instanceof ServerPlayer serverPlayer)
            || !isUsable(player, false))
        {
            return;
        }

        createServerComputer();

        NetworkHooks.openScreen(
            serverPlayer,
            new SimpleMenuProvider(
                (containerId, inventory, openingPlayer) ->
                    new ContainerComputer(
                        MenuRegistration.COMPUTER.get(),
                        containerId,
                        this
                    ),
                Component.empty()
            ),
            buffer -> buffer.writeBlockPos(getBlockPos())
        );
    }

    @Override
    public void readDescription(CompoundTag tag)
    {
        super.readDescription(tag);
        updateBlock();
    }

    public boolean isUsableByPlayer(Player player)
    {
        return isUsable(player, false);
    }

    public Direction getDirection()
    {
        return getBlockState().getValue(BlockComputer.Properties.FACING);
    }

    public void setDirection(Direction direction)
    {
        if (direction.getAxis().isVertical())
        {
            direction = Direction.NORTH;
        }

        BlockState state = getBlockState();

        if (state.hasProperty(BlockComputer.Properties.FACING))
        {
            setWorldBlockState(
                state.setValue(BlockComputer.Properties.FACING, direction)
            );

            updateInput();
        }
    }

    @Override
    protected int remapLocalSide(int side)
    {
        int[] sideMap = { 0, 1, 2, 3, 5, 4 };
        return side >= 0 && side < sideMap.length ? sideMap[side] : side;
    }

    public int remapGlobalSide(int side)
    {
        int[] sideMap = { 0, 1, 2, 3, 5, 4 };
        return side >= 0 && side < sideMap.length ? sideMap[side] : side;
    }
    
    public String getLabel()
    {
        return m_label;
    }
}
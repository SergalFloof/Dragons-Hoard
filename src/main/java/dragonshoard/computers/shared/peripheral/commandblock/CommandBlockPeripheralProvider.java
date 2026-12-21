package dragonshoard.computers.shared.peripheral.commandblock;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.api.peripheral.IPeripheralProvider;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class CommandBlockPeripheralProvider implements IPeripheralProvider
{
    @Nullable
    @Override
    public IPeripheral getPeripheral(
    		
        @Nonnull Level world,
        @Nonnull BlockPos pos,
        @Nonnull Direction side
    )
    {
    	if (!DragonsComputers.enableCommandBlock)
    	{
    	    return null;
    	}
        BlockEntity tile = world.getBlockEntity(pos);

        if (tile instanceof CommandBlockEntity commandBlock)
        {
            return new CommandBlockPeripheral(commandBlock);
        }

        return null;
    }
}
package dragonshoard.computers.shared.peripheral.commandblock;

import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.api.peripheral.IComputerAccess;
import dragonshoard.computers.api.peripheral.IPeripheral;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.BaseCommandBlock;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static dragonshoard.computers.core.apis.ArgumentHelper.getString;

public class CommandBlockPeripheral implements IPeripheral
{
    private final CommandBlockEntity commandBlock;

    public CommandBlockPeripheral(CommandBlockEntity commandBlock)
    {
        this.commandBlock = commandBlock;
    }

    @Nonnull
    @Override
    public String getType()
    {
        return "command";
    }

    @Nonnull
    @Override
    public String[] getMethodNames()
    {
        return new String[] {
            "getCommand",
            "setCommand",
            "runCommand"
        };
    }

    @Nullable
    @Override
    public Object[] callMethod(
        @Nonnull IComputerAccess computer,
        @Nonnull ILuaContext context,
        int method,
        @Nonnull Object[] arguments
    ) throws LuaException, InterruptedException
    {
        switch (method)
        {
            case 0:
            {
                // getCommand
                return context.executeMainThreadTask(() ->
                {
                    BaseCommandBlock logic = commandBlock.getCommandBlock();

                    return new Object[] {
                        logic.getCommand()
                    };
                });
            }

            case 1:
            {
                // setCommand
                String command = getString(arguments, 0);

                context.issueMainThreadTask(() ->
                {
                    Level level = commandBlock.getLevel();

                    if (level != null)
                    {
                        BlockPos pos = commandBlock.getBlockPos();

                        commandBlock.getCommandBlock().setCommand(command);

                        level.sendBlockUpdated(
                            pos,
                            commandBlock.getBlockState(),
                            commandBlock.getBlockState(),
                            3
                        );
                    }

                    return null;
                });

                return null;
            }

            case 2:
            {
                // runCommand
                return context.executeMainThreadTask(() ->
                {
                    Level level = commandBlock.getLevel();

                    if (!(level instanceof ServerLevel serverLevel))
                    {
                        return new Object[] {
                            false,
                            "Command failed"
                        };
                    }

                    BaseCommandBlock logic = commandBlock.getCommandBlock();

                    logic.performCommand(serverLevel);

                    int result = logic.getSuccessCount();

                    if (result > 0)
                    {
                        return new Object[] { true };
                    }

                    return new Object[] {
                        false,
                        "Command failed"
                    };
                });
            }

            default:
                return null;
        }
    }

    @Override
    public boolean equals(@Nullable IPeripheral other)
    {
        return other != null && other.getClass() == getClass();
    }
}
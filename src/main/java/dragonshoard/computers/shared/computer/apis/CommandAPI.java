package dragonshoard.computers.shared.computer.apis;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.core.apis.ILuaAPI;
import dragonshoard.computers.shared.computer.blocks.TileCommandComputer;

import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import javax.annotation.Nonnull;

import java.util.HashMap;
import java.util.Map;

import static dragonshoard.computers.core.apis.ArgumentHelper.getInt;
import static dragonshoard.computers.core.apis.ArgumentHelper.getString;

public class CommandAPI implements ILuaAPI
{
    private final TileCommandComputer computer;

    public CommandAPI(TileCommandComputer computer)
    {
        this.computer = computer;
    }

    @Override
    public String[] getNames()
    {
        return new String[] { "commands" };
    }

    @Override
    public void startup()
    {
    }

    @Override
    public void advance(double dt)
    {
    }

    @Override
    public void shutdown()
    {
    }

    @Nonnull
    @Override
    public String[] getMethodNames()
    {
        return new String[]
        {
            "exec",
            "execAsync",
            "list",
            "getBlockPosition",
            "getBlockInfos",
            "getBlockInfo"
        };
    }

    private Map<Object, Object> createOutput(String output)
    {
        Map<Object, Object> result = new HashMap<>(1);
        result.put(1, output);
        return result;
    }

    private Object[] doCommand(String command)
    {
        Level level = computer.getLevel();

        MinecraftServer server = level == null ? null : level.getServer();

        if (server == null || !server.isCommandBlockEnabled())
        {
            return new Object[]
            {
                false,
                createOutput("Command blocks disabled by server")
            };
        }

        try
        {
            TileCommandComputer.CommandSender sender = computer.getCommandSender();
            sender.clearOutput();

            CommandSourceStack source = sender.createCommandSourceStack();

            int result = server.getCommands()
                .performPrefixedCommand(source, command);

            return new Object[]
            {
                result > 0,
                sender.copyOutput()
            };
        }
        catch (Throwable t)
        {
            if (DragonsComputers.logPeripheralErrors && DragonsComputers.log != null)
            {
                DragonsComputers.log.error("Error running command.", t);
            }

            return new Object[]
            {
                false,
                createOutput("Java Exception Thrown: " + t)
            };
        }
    }

    private Object getBlockInfo(Level level, BlockPos pos)
    {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        String name = BuiltInRegistries.BLOCK.getKey(block).toString();

        Map<Object, Object> table = new HashMap<>();
        table.put("name", name);

        // Modern Minecraft no longer has the old block metadata system.
        table.put("metadata", 0);

        Map<Object, Object> stateTable = new HashMap<>();

        for (Map.Entry<Property<?>, Comparable<?>> entry : state.getValues().entrySet())
        {
            Property<?> property = entry.getKey();
            Comparable<?> value = entry.getValue();

            stateTable.put(
                property.getName(),
                getPropertyValue(property, value)
            );
        }

        table.put("state", stateTable);

        // TODO: NBT data?
        return table;
    }

    private static <T extends Comparable<T>> String getPropertyValue(
        Property<T> property,
        Comparable<?> value
    )
    {
        return property.getName((T) value);
    }

    @Override
    public Object[] callMethod(
        @Nonnull ILuaContext context,
        int method,
        @Nonnull Object[] arguments
    ) throws LuaException, InterruptedException
    {
        switch (method)
        {
            case 0:
            {
                // exec
                final String command = getString(arguments, 0);

                return context.executeMainThreadTask(
                    () -> doCommand(command)
                );
            }

            case 1:
            {
                // execAsync
                final String command = getString(arguments, 0);

                long taskID = context.issueMainThreadTask(
                    () -> doCommand(command)
                );

                return new Object[] { taskID };
            }

            case 2:
            {
                // list
                return context.executeMainThreadTask(() ->
                {
                    int i = 1;
                    Map<Object, Object> result = new HashMap<>();

                    Level level = computer.getLevel();
                    MinecraftServer server = level == null ? null : level.getServer();

                    if (server != null)
                    {
                        CommandSourceStack source =
                            computer.getCommandSender().createCommandSourceStack();

                        for (CommandNode<CommandSourceStack> command
                            : server.getCommands().getDispatcher()
                                .getRoot().getChildren())
                        {
                            try
                            {
                                if (command.canUse(source))
                                {
                                    result.put(i++, command.getName());
                                }
                            }
                            catch (Throwable t)
                            {
                                // Ignore commands with broken permission checks.
                                if (DragonsComputers.logPeripheralErrors
                                    && DragonsComputers.log != null)
                                {
                                    DragonsComputers.log.error(
                                        "Error checking permissions of command.",
                                        t
                                    );
                                }
                            }
                        }
                    }

                    return new Object[] { result };
                });
            }

            case 3:
            {
                // getBlockPosition
                BlockPos pos = computer.getBlockPos();

                return new Object[]
                {
                    pos.getX(),
                    pos.getY(),
                    pos.getZ()
                };
            }

            case 4:
            {
                // getBlockInfos
                final int minx = getInt(arguments, 0);
                final int miny = getInt(arguments, 1);
                final int minz = getInt(arguments, 2);
                final int maxx = getInt(arguments, 3);
                final int maxy = getInt(arguments, 4);
                final int maxz = getInt(arguments, 5);

                return context.executeMainThreadTask(() ->
                {
                    Level level = computer.getLevel();

                    if (level == null)
                    {
                        throw new LuaException("World is unavailable");
                    }

                    BlockPos min = new BlockPos(
                        Math.min(minx, maxx),
                        Math.min(miny, maxy),
                        Math.min(minz, maxz)
                    );

                    BlockPos max = new BlockPos(
                        Math.max(minx, maxx),
                        Math.max(miny, maxy),
                        Math.max(minz, maxz)
                    );

                    if (!level.isInWorldBounds(min) || !level.isInWorldBounds(max))
                    {
                        throw new LuaException("Co-ordinates out of range");
                    }

                    long volume =
                        (long) (max.getX() - min.getX() + 1)
                        * (max.getY() - min.getY() + 1)
                        * (max.getZ() - min.getZ() + 1);

                    if (volume > 4096)
                    {
                        throw new LuaException("Too many blocks");
                    }

                    int i = 1;
                    Map<Object, Object> results = new HashMap<>();

                    for (int y = min.getY(); y <= max.getY(); ++y)
                    {
                        for (int z = min.getZ(); z <= max.getZ(); ++z)
                        {
                            for (int x = min.getX(); x <= max.getX(); ++x)
                            {
                                BlockPos pos = new BlockPos(x, y, z);
                                results.put(i++, getBlockInfo(level, pos));
                            }
                        }
                    }

                    return new Object[] { results };
                });
            }

            case 5:
            {
                // getBlockInfo
                final int x = getInt(arguments, 0);
                final int y = getInt(arguments, 1);
                final int z = getInt(arguments, 2);

                return context.executeMainThreadTask(() ->
                {
                    Level level = computer.getLevel();

                    if (level == null)
                    {
                        throw new LuaException("World is unavailable");
                    }

                    BlockPos position = new BlockPos(x, y, z);

                    if (level.isInWorldBounds(position))
                    {
                        return new Object[]
                        {
                            getBlockInfo(level, position)
                        };
                    }

                    throw new LuaException("Co-ordinates out of range");
                });
            }

            default:
            {
                return null;
            }
        }
    }
}
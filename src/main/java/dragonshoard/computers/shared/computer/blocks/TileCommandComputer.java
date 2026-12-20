package dragonshoard.computers.shared.computer.blocks;

import dragonshoard.computers.shared.computer.apis.CommandAPI;
import dragonshoard.computers.shared.computer.core.IComputer;
import dragonshoard.computers.shared.computer.core.ServerComputer;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.HashMap;
import java.util.Map;

public class TileCommandComputer extends TileComputer
{
    public class CommandSender implements CommandSource
    {
        private final Map<Integer, String> outputTable = new HashMap<>();

        public void clearOutput()
        {
            outputTable.clear();
        }

        public Map<Integer, String> getOutput()
        {
            return outputTable;
        }

        public Map<Integer, String> copyOutput()
        {
            return new HashMap<>(outputTable);
        }

        @Override
        public void sendSystemMessage(Component message)
        {
            if (level != null
                && level.getGameRules().getBoolean(GameRules.RULE_COMMANDBLOCKOUTPUT))
            {
                outputTable.put(
                    outputTable.size() + 1,
                    message.getString()
                );
            }
        }

        @Override
        public boolean acceptsSuccess()
        {
            return level != null
                && level.getGameRules().getBoolean(GameRules.RULE_COMMANDBLOCKOUTPUT);
        }

        @Override
        public boolean acceptsFailure()
        {
            return level != null
                && level.getGameRules().getBoolean(GameRules.RULE_COMMANDBLOCKOUTPUT);
        }

        @Override
        public boolean shouldInformAdmins()
        {
            return false;
        }

        public CommandSourceStack createCommandSourceStack()
        {
            if (!(level instanceof ServerLevel serverLevel))
            {
                throw new IllegalStateException(
                    "Command computers require a server level."
                );
            }

            MinecraftServer server = serverLevel.getServer();

            IComputer computer = TileCommandComputer.this.getComputer();

            String name = "@";

            if (computer != null && computer.getLabel() != null)
            {
                name = computer.getLabel();
            }

            Component displayName = Component.literal(name);

            return new CommandSourceStack(
                this,
                Vec3.atCenterOf(getBlockPos()),
                Vec2.ZERO,
                serverLevel,
                2,
                name,
                displayName,
                server,
                null
            );
        }
    }

    private final CommandSender commandSender;

    public TileCommandComputer(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);
        commandSender = new CommandSender();
    }

    @Override
    public Direction getDirection()
    {
        BlockState state = getBlockState();

        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING))
        {
            return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }

        return Direction.NORTH;
    }

    @Override
    public void setDirection(Direction direction)
    {
        if (direction.getAxis().isVertical())
        {
            direction = Direction.NORTH;
        }

        BlockState state = getBlockState();

        if (level != null
            && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING))
        {
            level.setBlock(
                getBlockPos(),
                state.setValue(
                    BlockStateProperties.HORIZONTAL_FACING,
                    direction
                ),
                3
            );

            updateInput();
        }
    }

    public CommandSender getCommandSender()
    {
        return commandSender;
    }

    @Override
    protected ServerComputer createComputer(int instanceID, int id)
    {
        ServerComputer computer = (ServerComputer) super.createComputer(
            instanceID,
            id
        );

        if (computer != null)
        {
            computer.addAPI(new CommandAPI(this));
        }

        return computer;
    }

    @Override
    public boolean isUsable(Player player, boolean ignoreRange)
    {
        MinecraftServer server = player.getServer();

        if (server == null || !server.isCommandBlockEnabled())
        {
            player.sendSystemMessage(
                Component.translatable("advMode.notEnabled")
            );

            return false;
        }

        if (player.hasPermissions(2) && player.getAbilities().instabuild)
        {
            return super.isUsable(player, ignoreRange);
        }

        player.sendSystemMessage(
            Component.translatable("advMode.notAllowed")
        );

        return false;
    }
}
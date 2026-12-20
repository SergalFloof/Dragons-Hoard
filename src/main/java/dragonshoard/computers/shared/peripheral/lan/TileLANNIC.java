package dragonshoard.computers.shared.peripheral.lan;

import dragonshoard.computers.ComputerCraftConfig;
import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.api.peripheral.IComputerAccess;
import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.peripheral.common.BlockPeripheral;
import dragonshoard.computers.shared.peripheral.common.TilePeripheralBase;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class TileLANNIC extends TilePeripheralBase
{
    private static final int MAX_CHANNEL = 128;
    private static final int TICKS_PER_SEND = 2;
    private static final int MAX_SEND_QUEUE_LENGTH = 25;
    
    private final IPeripheral peripheral = new LANNICPeripheral();
    
    private static final AABB[] MOUNTING_BOUNDS =
    	{
    	    new AABB(0.125, 0.0, 0.125, 0.875, 0.1875, 0.875), // Down
    	    new AABB(0.125, 0.8125, 0.125, 0.875, 1.0, 0.875), // Up
    	    new AABB(0.125, 0.125, 0.0, 0.875, 0.875, 0.1875), // North
    	    new AABB(0.125, 0.125, 0.8125, 0.875, 0.875, 1.0), // South
    	    new AABB(0.0, 0.125, 0.125, 0.1875, 0.875, 0.875), // West
    	    new AABB(0.8125, 0.125, 0.125, 1.0, 0.875, 0.875)  // East
    	};

    private static final String[] METHOD_NAMES =
    	{
    	    "send",
    	    "sendChannel",
    	    "setDefaultChannel",
    	    "getDefaultChannel",
    	    "setPromiscuous",
    	    "getPromiscuous",
    	    "sendFrom",
    	    "setListening",
    	    "getListening"
    	};

    private int defaultSendChannel = 1;
    private boolean promiscuous;

    private long channelMask1 = 1;
    private long channelMask2 = 0;

    private int ticksUntilNextSend;

    @Nullable
    private IComputerAccess computer;

    @Nullable
    private String computerSide;

    private final ConcurrentLinkedQueue<SendQueueEntry> sendQueue =
        new ConcurrentLinkedQueue<>();

    private final AtomicInteger sendQueueLength =
        new AtomicInteger();

    private static class SendQueueEntry
    {
        final int channel;
        final int sender;
        final String message;

        SendQueueEntry(int channel, int sender, String message)
        {
            this.channel = channel;
            this.sender = sender;
            this.message = message;
        }
    }

    public TileLANNIC(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);
    }

 // ---------------------------------------------------------------------
 // Peripheral
 // ---------------------------------------------------------------------

 @Nullable
 @Override
 public IPeripheral getPeripheral(Direction side)
 {
     return side == getDirection() ? peripheral : null;
 }

 private class LANNICPeripheral implements IPeripheral
 {
     @Nonnull
     @Override
     public String getType()
     {
         return "LAN NIC";
     }

     @Nonnull
     public String[] getMethodNames()
     {
    	 return METHOD_NAMES;
     }

     @Nullable
     @Override
     public Object[] callMethod(
         @Nonnull IComputerAccess computer,
         @Nonnull ILuaContext context,
         int method,
         @Nonnull Object[] arguments
     ) throws LuaException
     {
         return TileLANNIC.this.callMethod(
             computer,
             context,
             method,
             arguments
         );
     }

     @Override
     public void attach(@Nonnull IComputerAccess computer)
     {
         TileLANNIC.this.attach(computer);
     }

     @Override
     public void detach(@Nonnull IComputerAccess computer)
     {
         TileLANNIC.this.detach(computer);
     }

     @Override
     public boolean equals(@Nullable IPeripheral other)
     {
         return other == this;
     }
 }

    // ---------------------------------------------------------------------
    // Channel listening
    // ---------------------------------------------------------------------

    private boolean isListeningOn(int channel)
    {
        if (channel < 1)
        {
            return promiscuous
                || (computer != null && channel == -computer.getID());
        }

        if (channel > MAX_CHANNEL)
        {
            return false;
        }

        if (channel <= 64)
        {
            return ((channelMask1 >> (channel - 1)) & 1) != 0;
        }

        return ((channelMask2 >> (channel - 65)) & 1) != 0;
    }

    private void setListeningOn(int channel, boolean state)
    {
        if (channel < 1 || channel > MAX_CHANNEL)
        {
            return;
        }

        if (channel <= 64)
        {
            if (state)
            {
                channelMask1 |= 1L << (channel - 1);
            }
            else
            {
                channelMask1 &= ~(1L << (channel - 1));
            }
        }
        else
        {
            if (state)
            {
                channelMask2 |= 1L << (channel - 65);
            }
            else
            {
                channelMask2 &= ~(1L << (channel - 65));
            }
        }
    }

    // ---------------------------------------------------------------------
    // Sending messages
    // ---------------------------------------------------------------------

    private void queueMessage(int channel, int sender, String message)
        throws LuaException
    {
        if (sendQueueLength.get() >= MAX_SEND_QUEUE_LENGTH)
        {
            throw new LuaException("Buffer full");
        }

        sendQueueLength.incrementAndGet();

        sendQueue.add(
            new SendQueueEntry(channel, sender, message)
        );
    }

    private synchronized void sendNow(int channel, int sender, String message)
    {
        if (!(level instanceof ServerLevel serverLevel))
        {
            return;
        }

        WorldNetworkData.CableNet network =
            WorldNetworkData.getForWorld(serverLevel).getNet(getBlockPos());

        if (network == null)
        {
            if (computer != null)
            {
                computer.queueEvent(
                    "lan_error",
                    new Object[]
                    {
                        "Unknown network. Break and replace "
                            + computerSide + " modem."
                    }
                );
            }

            return;
        }

        Set<BlockPos> invalidNICs = null;

        for (BlockPos pos : network.nics)
        {
            if (!serverLevel.hasChunkAt(pos))
            {
                continue;
            }

            if (serverLevel.getBlockEntity(pos) instanceof TileLANNIC nic)
            {
                if (nic != this)
                {
                    nic.receive(channel, sender, message);
                }
            }
            else
            {
                if (invalidNICs == null)
                {
                    invalidNICs = new java.util.HashSet<>();
                }

                invalidNICs.add(pos);
            }
        }

        if (invalidNICs != null)
        {
            WorldNetworkData data =
                WorldNetworkData.getForWorld(serverLevel);

            for (BlockPos pos : invalidNICs)
            {
                data.removeNIC(pos);
            }
        }
    }

    private synchronized void receive(
        int channel,
        int sender,
        String message
    )
    {
        if (!isListeningOn(channel))
        {
            return;
        }

        if (computer == null)
        {
            return;
        }

        computer.queueEvent(
            "lan_message",
            new Object[]
            {
                computerSide,
                sender,
                channel,
                message
            }
        );
    }

    // ---------------------------------------------------------------------
    // Ticking
    // ---------------------------------------------------------------------

    @Override
    public void tick()
    {
        super.tick();

        if (level == null || level.isClientSide)
        {
            return;
        }

        if (ticksUntilNextSend > 0)
        {
            ticksUntilNextSend--;
            return;
        }

        SendQueueEntry entry = sendQueue.poll();

        if (entry != null)
        {
            sendQueueLength.decrementAndGet();
            ticksUntilNextSend = TICKS_PER_SEND;

            sendNow(
                entry.channel,
                entry.sender,
                entry.message
            );
        }
    }

    // ---------------------------------------------------------------------
    // Lua method calls
    // ---------------------------------------------------------------------

    @Nullable
    public Object[] callMethod(
        @Nonnull IComputerAccess computer,
        @Nonnull ILuaContext context,
        int method,
        @Nonnull Object[] arguments
    ) throws LuaException
    {
        int channel;

        switch (method)
        {
            case 0: // send
            {
                if (arguments.length < 1
                    || !(arguments[0] instanceof String message))
                {
                    throw new LuaException(
                        "Argument must be string"
                    );
                }

                synchronized (this)
                {
                    channel = defaultSendChannel;
                }

                queueMessage(channel, computer.getID(), message);
                return null;
            }

            case 1: // sendChannel
            {
                if (arguments.length < 2
                    || !(arguments[0] instanceof Number number)
                    || !(arguments[1] instanceof String message))
                {
                    throw new LuaException(
                        "Expected a channel number and a message string"
                    );
                }

                channel = number.intValue();

                if (channel > MAX_CHANNEL)
                {
                    throw new LuaException(
                        "Channel out of range (must be "
                            + MAX_CHANNEL + " or lower)"
                    );
                }

                queueMessage(channel, computer.getID(), message);
                return null;
            }

            case 2: // setDefaultChannel
            {
                if (arguments.length < 1
                    || !(arguments[0] instanceof Number number))
                {
                    throw new LuaException(
                        "Argument must be number"
                    );
                }

                channel = number.intValue();

                if (channel > MAX_CHANNEL)
                {
                    throw new LuaException(
                        "Channel out of range (must be "
                            + MAX_CHANNEL + " or lower)"
                    );
                }

                synchronized (this)
                {
                    defaultSendChannel = channel;
                }

                return null;
            }

            case 3: // getDefaultChannel
            {
                synchronized (this)
                {
                    return new Object[] { defaultSendChannel };
                }
            }

            case 4: // setPromiscuous
            {
                if (arguments.length < 1
                    || !(arguments[0] instanceof Boolean value))
                {
                    throw new LuaException(
                        "Argument must be boolean"
                    );
                }

                synchronized (this)
                {
                    promiscuous = value;
                }

                return null;
            }

            case 5: // getPromiscuous
            {
                synchronized (this)
                {
                    return new Object[] { promiscuous };
                }
            }
            
            case 6: // sendFrom
            {
            	if (!ComputerCraftConfig.ENABLE_LAN_SEND_FROM.get())
                {
                    throw new LuaException(
                        "sendFrom is disabled on this server"
                    );
                }

                if (arguments.length < 3
                    || !(arguments[0] instanceof Number channelNumber)
                    || !(arguments[1] instanceof Number senderNumber)
                    || !(arguments[2] instanceof String message))
                {
                    throw new LuaException(
                        "Expected a channel number, sender number, and message string"
                    );
                }

                channel = channelNumber.intValue();

                if (channel > MAX_CHANNEL)
                {
                    throw new LuaException(
                        "Channel out of range (must be "
                            + MAX_CHANNEL + " or lower)"
                    );
                }

                int sender = senderNumber.intValue();

                queueMessage(channel, sender, message);
                return null;
            }

            case 7: // setListening
            {
                if (arguments.length < 2
                    || !(arguments[0] instanceof Number number)
                    || !(arguments[1] instanceof Boolean value))
                {
                    throw new LuaException(
                        "Expected a channel number and a boolean"
                    );
                }

                channel = number.intValue();

                if (channel < 1 || channel > MAX_CHANNEL)
                {
                    throw new LuaException(
                        "Channel out of range (must be between 1 and "
                            + MAX_CHANNEL + " inclusive)"
                    );
                }

                synchronized (this)
                {
                    setListeningOn(channel, value);
                }

                return null;
            }

            case 8: // getListening
            {
                if (arguments.length < 1
                    || !(arguments[0] instanceof Number number))
                {
                    throw new LuaException(
                        "Argument must be number"
                    );
                }

                channel = number.intValue();

                synchronized (this)
                {
                    return new Object[]
                    {
                        isListeningOn(channel)
                    };
                }
            }

            default:
                throw new LuaException("Unknown method");
        }
    }

    // ---------------------------------------------------------------------
    // Computer attachment
    // ---------------------------------------------------------------------

    public synchronized void attach(IComputerAccess computer)
    {
        if (this.computer == null)
        {
            this.computer = computer;
            computerSide = computer.getAttachmentName();
        }
    }

    public synchronized void detach(IComputerAccess computer)
    {
        if (this.computer == computer)
        {
            this.computer = null;
            computerSide = null;

            channelMask1 = 1;
            channelMask2 = 0;

            defaultSendChannel = 1;
            promiscuous = false;
        }
    }
    
    @Override
    public void destroy()
    {
        super.destroy();

        if (level instanceof ServerLevel serverLevel)
        {
            WorldNetworkData.getForWorld(serverLevel)
                .removeNIC(getBlockPos());
        }
    }
    
    @Override
    protected boolean allowsVerticalDirection()
    {
        return true;
    }
    
    @Override
    public Direction getDirection()
    {
        return getBlockState().getValue(
            BlockPeripheral.Properties.FACING
        );
    }
    
    @Override
    @Nonnull
    public AABB getBounds()
    {
        return MOUNTING_BOUNDS[getDirection().ordinal()];
    }

    @Override
    public boolean isSolidOnSide(int side)
    {
        return false;
    }

    @Override
    public void onNeighbourChange()
    {
        if (level == null)
        {
            return;
        }

        Direction direction = getDirection();
        BlockPos supportPos = getBlockPos().relative(direction);

        if (!level.getBlockState(supportPos).isFaceSturdy(
            level,
            supportPos,
            direction.getOpposite()
        ))
        {
            getBlock().dropAllItems(level, getBlockPos(), false);
            level.removeBlock(getBlockPos(), false);
        }
    }
}
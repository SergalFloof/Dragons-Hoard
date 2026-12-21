package dragonshoard.computers.shared.computer.core;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.ComputerCraftAPI;
import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.filesystem.IWritableMount;
import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.core.apis.IAPIEnvironment;
import dragonshoard.computers.core.apis.ILuaAPI;
import dragonshoard.computers.core.computer.Computer;
import dragonshoard.computers.core.computer.IComputerEnvironment;
import dragonshoard.computers.shared.common.ServerTerminal;
import dragonshoard.computers.shared.network.ComputerCraftPacket;
import dragonshoard.computers.shared.network.INetworkedThing;
import dragonshoard.computers.shared.util.NBTUtil;
import dragonshoard.computers.shared.util.InputDebugLog;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;

import java.io.InputStream;

public class ServerComputer extends ServerTerminal
    implements IComputer, IComputerEnvironment, INetworkedThing
{
    private final int m_instanceID;

    private Level m_world;
    private BlockPos m_position;

    private final Computer m_computer;
    private CompoundTag m_userData;
    private boolean m_changed;

    private boolean m_changedLastFrame;
    private int m_ticksSincePing;

    public ServerComputer(
        Level world,
        int computerID,
        String label,
        int instanceID,
        ComputerFamily family,
        int terminalWidth,
        int terminalHeight
    )
    {
        super(family != ComputerFamily.Normal, terminalWidth, terminalHeight);

        m_instanceID = instanceID;
        m_world = world;
        m_position = null;

        m_computer = new Computer(this, getTerminal(), computerID);
        m_computer.setLabel(label);

        m_userData = null;
        m_changed = false;
        m_changedLastFrame = false;
        m_ticksSincePing = 0;
    }

    public Level getWorld()
    {
        return m_world;
    }

    public void setWorld(Level world)
    {
        m_world = world;
    }

    public BlockPos getPosition()
    {
        return m_position;
    }

    public void setPosition(BlockPos pos)
    {
        m_position = pos.immutable();
    }

    public IAPIEnvironment getAPIEnvironment()
    {
        return m_computer.getAPIEnvironment();
    }

    @Override
    public void update()
    {
        super.update();

        m_computer.advance(0.05);

        m_changedLastFrame = m_changed || m_computer.pollChanged();
        m_computer.clearChanged();
        m_changed = false;

        m_ticksSincePing++;
    }

    public void keepAlive()
    {
        m_ticksSincePing = 0;
    }

    public boolean hasTimedOut()
    {
        return m_ticksSincePing > 100;
    }

    public boolean hasOutputChanged()
    {
        return m_changedLastFrame;
    }

    public void unload()
    {
        m_computer.unload();
    }

    public CompoundTag getUserData()
    {
        if (m_userData == null)
        {
            m_userData = new CompoundTag();
        }

        return m_userData;
    }

    public void updateUserData()
    {
        m_changed = true;
    }

    public void broadcastState()
    {
        ComputerCraftPacket packet = new ComputerCraftPacket();
        packet.m_packetType = ComputerCraftPacket.ComputerChanged;
        packet.m_dataInt = new int[] { getInstanceID() };
        packet.m_dataNBT = new CompoundTag();

        writeDescription(packet.m_dataNBT);

        DragonsComputers.sendToAllPlayers(packet);
    }

    public void sendState(ServerPlayer player)
    {
        ComputerCraftPacket packet = new ComputerCraftPacket();
        packet.m_packetType = ComputerCraftPacket.ComputerChanged;
        packet.m_dataInt = new int[] { getInstanceID() };
        packet.m_dataNBT = new CompoundTag();

        writeDescription(packet.m_dataNBT);

        DragonsComputers.sendToPlayer(player, packet);
    }

    public void broadcastDelete()
    {
        ComputerCraftPacket packet = new ComputerCraftPacket();
        packet.m_packetType = ComputerCraftPacket.ComputerDeleted;
        packet.m_dataInt = new int[] { getInstanceID() };

        DragonsComputers.sendToAllPlayers(packet);
    }

    public IWritableMount getRootMount()
    {
        return m_computer.getRootMount();
    }

    public int assignID()
    {
        return m_computer.assignID();
    }

    public void setID(int id)
    {
        m_computer.setID(id);
    }

    // IComputer

    @Override
    public int getInstanceID()
    {
        return m_instanceID;
    }

    @Override
    public int getID()
    {
        return m_computer.getID();
    }

    @Override
    public String getLabel()
    {
        return m_computer.getLabel();
    }

    @Override
    public boolean isOn()
    {
        return m_computer.isOn();
    }

    @Override
    public boolean isCursorDisplayed()
    {
        return m_computer.isOn() && m_computer.isBlinking();
    }

    @Override
    public void turnOn()
    {
        m_computer.turnOn();
    }

    @Override
    public void shutdown()
    {
        m_computer.shutdown();
    }

    @Override
    public void reboot()
    {
        m_computer.reboot();
    }

    @Override
    public void queueEvent(String event)
    {
        queueEvent(event, null);
    }

    @Override
    public void queueEvent(String event, Object[] arguments)
    {
        m_computer.queueEvent(event, arguments);
    }

    public int getRedstoneOutput(int side)
    {
        return m_computer.getRedstoneOutput(side);
    }

    public void setRedstoneInput(int side, int level)
    {
        m_computer.setRedstoneInput(side, level);
    }

    public int getBundledRedstoneOutput(int side)
    {
        return m_computer.getBundledRedstoneOutput(side);
    }

    public void setBundledRedstoneInput(int side, int combination)
    {
        m_computer.setBundledRedstoneInput(side, combination);
    }

    public void addAPI(ILuaAPI api)
    {
        m_computer.addAPI(api);
    }

    public void setPeripheral(int side, IPeripheral peripheral)
    {
        m_computer.setPeripheral(side, peripheral);
    }

    public IPeripheral getPeripheral(int side)
    {
        return m_computer.getPeripheral(side);
    }

    public void setLabel(String label)
    {
        m_computer.setLabel(label);
    }

    // IComputerEnvironment

    @Override
    public double getTimeOfDay()
    {
        return (double) ((m_world.getDayTime() + 6000) % 24000) / 1000.0;
    }

    @Override
    public int getDay()
    {
        return (int) ((m_world.getDayTime() + 6000) / 24000) + 1;
    }

    @Override
    public IWritableMount createSaveDirMount(String subPath, long capacity)
    {
        return ComputerCraftAPI.createSaveDirMount(m_world, subPath, capacity);
    }

    @Override
    public IMount createResourceMount(String domain, String subPath)
    {
        return ComputerCraftAPI.createResourceMount(DragonsComputers.class, domain, subPath);
    }

    @Override
    public InputStream createResourceFile(String domain, String subPath)
    {
        return DragonsComputers.getResourceFile(DragonsComputers.class, domain, subPath);
    }

    @Override
    public long getComputerSpaceLimit()
    {
        return DragonsComputers.computerSpaceLimit;
    }

    @Override
    public String getHostString()
    {
        return "ComputerCraft ${version} (Minecraft "
            + SharedConstants.getCurrentVersion().getName() + ")";
    }

    @Override
    public int assignNewID()
    {
        return DragonsComputers.createUniqueNumberedSaveDir(m_world, "computer");
    }

    // Networking

    @Override
    public void writeDescription(CompoundTag tag)
    {
        super.writeDescription(tag);

        tag.putInt("id", m_computer.getID());

        String label = m_computer.getLabel();
        if (label != null)
        {
            tag.putString("label", label);
        }

        tag.putBoolean("on", m_computer.isOn());
        tag.putBoolean("blinking", m_computer.isBlinking());

        if (m_userData != null)
        {
            tag.put("userData", m_userData.copy());
        }
    }

    // INetworkedThing

    @Override
    public void handlePacket(ComputerCraftPacket packet, Player sender)
    {
        InputDebugLog.log("SERVER received packet type=" + packet.m_packetType
            + ", computer=" + getInstanceID()
            + ", sender=" + (sender == null ? "null" : sender.getGameProfile().getName()));

        // Allow computer/tile updates as they may happen at any time.
        if (packet.requiresContainer())
        {
            if (sender == null)
            {
                InputDebugLog.log("SERVER rejected packet: sender is null");
                return;
            }

            AbstractContainerMenu container = sender.containerMenu;

            if (!(container instanceof IContainerComputer))
            {
                InputDebugLog.log("SERVER rejected packet: open container is "
                    + container.getClass().getName());
                return;
            }

            IComputer computer =
                ((IContainerComputer) container).getComputer();

            if (computer != this)
            {
                InputDebugLog.log("SERVER rejected packet: open container computer mismatch");
                return;
            }

            InputDebugLog.log("SERVER container validation passed");
        }

        // Receive packets sent from the client to the server.
        switch (packet.m_packetType)
        {
            case ComputerCraftPacket.TurnOn:
            {
                turnOn();
                break;
            }

            case ComputerCraftPacket.Reboot:
            {
                reboot();
                break;
            }

            case ComputerCraftPacket.Shutdown:
            {
                shutdown();
                break;
            }

            case ComputerCraftPacket.QueueEvent:
            {
                if (packet.m_dataString == null
                    || packet.m_dataString.length == 0)
                {
                    break;
                }

                String event = packet.m_dataString[0];
                InputDebugLog.log("SERVER queueing event='" + event + "'");

                Object[] arguments = null;
                if (packet.m_dataNBT != null)
                {
                    arguments = NBTUtil.decodeObjects(packet.m_dataNBT);
                }

                queueEvent(event, arguments);
                break;
            }

            case ComputerCraftPacket.SetLabel:
            {
                String label =
                    packet.m_dataString != null
                    && packet.m_dataString.length >= 1
                        ? packet.m_dataString[0]
                        : null;

                setLabel(label);
                break;
            }

            case ComputerCraftPacket.RequestComputerUpdate:
            {
            	if (sender instanceof ServerPlayer serverPlayer)
            	{
            	    sendState(serverPlayer);
            	}
                break;
            }
        }
    }
}
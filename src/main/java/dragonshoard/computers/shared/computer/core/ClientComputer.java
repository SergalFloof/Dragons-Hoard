package dragonshoard.computers.shared.computer.core;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.common.ClientTerminal;
import dragonshoard.computers.shared.network.ComputerCraftPacket;
import dragonshoard.computers.shared.network.INetworkedThing;
import dragonshoard.computers.shared.util.NBTUtil;
import dragonshoard.computers.shared.util.InputDebugLog;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.Objects;

public class ClientComputer extends ClientTerminal
    implements IComputer, INetworkedThing
{
    private final int m_instanceID;

    private int m_computerID;
    private String m_label;
    private boolean m_on;
    private boolean m_blinking;
    private boolean m_changed;
    private CompoundTag m_userData;

    private boolean m_changedLastFrame;

    public ClientComputer(int instanceID)
    {
        super(false);
        m_instanceID = instanceID;

        m_computerID = -1;
        m_label = null;
        m_on = false;
        m_blinking = false;
        m_changed = true;
        m_userData = null;
        m_changedLastFrame = false;
    }

    @Override
    public void update()
    {
        super.update();

        m_changedLastFrame = m_changed;
        m_changed = false;
    }

    public boolean hasOutputChanged()
    {
        return m_changedLastFrame;
    }

    public CompoundTag getUserData()
    {
        return m_userData;
    }

    public void requestState()
    {
        // Request state from server.
        ComputerCraftPacket packet = new ComputerCraftPacket();
        packet.m_packetType = ComputerCraftPacket.RequestComputerUpdate;
        packet.m_dataInt = new int[] { getInstanceID() };

        DragonsComputers.sendToServer(packet);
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
        return m_computerID;
    }

    @Override
    public String getLabel()
    {
        return m_label;
    }

    @Override
    public boolean isOn()
    {
        return m_on;
    }

    @Override
    public boolean isCursorDisplayed()
    {
        return m_on && m_blinking;
    }

    @Override
    public void turnOn()
    {
        ComputerCraftPacket packet = new ComputerCraftPacket();
        packet.m_packetType = ComputerCraftPacket.TurnOn;
        packet.m_dataInt = new int[] { m_instanceID };

        DragonsComputers.sendToServer(packet);
    }

    @Override
    public void shutdown()
    {
        ComputerCraftPacket packet = new ComputerCraftPacket();
        packet.m_packetType = ComputerCraftPacket.Shutdown;
        packet.m_dataInt = new int[] { m_instanceID };

        DragonsComputers.sendToServer(packet);
    }

    @Override
    public void reboot()
    {
        ComputerCraftPacket packet = new ComputerCraftPacket();
        packet.m_packetType = ComputerCraftPacket.Reboot;
        packet.m_dataInt = new int[] { m_instanceID };

        DragonsComputers.sendToServer(packet);
    }

    @Override
    public void queueEvent(String event)
    {
        queueEvent(event, null);
    }

    @Override
    public void queueEvent(String event, Object[] arguments)
    {
        InputDebugLog.log("CLIENT sending event='" + event + "' computer="
            + m_instanceID + ", argumentCount="
            + (arguments == null ? 0 : arguments.length));

        ComputerCraftPacket packet = new ComputerCraftPacket();
        packet.m_packetType = ComputerCraftPacket.QueueEvent;
        packet.m_dataInt = new int[] { m_instanceID };
        packet.m_dataString = new String[] { event };

        if (arguments != null)
        {
            packet.m_dataNBT = NBTUtil.encodeObjects(arguments);
        }

        DragonsComputers.sendToServer(packet);
    }

    @Override
    public void readDescription(CompoundTag tag)
    {
        super.readDescription(tag);

        int oldID = m_computerID;
        String oldLabel = m_label;
        boolean oldOn = m_on;
        boolean oldBlinking = m_blinking;
        CompoundTag oldUserData = m_userData;

        m_computerID = tag.getInt("id");
        m_label = tag.contains("label") ? tag.getString("label") : null;
        m_on = tag.getBoolean("on");
        m_blinking = tag.getBoolean("blinking");

        if (tag.contains("userData", CompoundTag.TAG_COMPOUND))
        {
            m_userData = tag.getCompound("userData").copy();
        }
        else
        {
            m_userData = null;
        }

        if (m_computerID != oldID
            || m_on != oldOn
            || m_blinking != oldBlinking
            || !Objects.equals(m_label, oldLabel)
            || !Objects.equals(m_userData, oldUserData))
        {
            m_changed = true;
        }
    }

    @Override
    public void handlePacket(ComputerCraftPacket packet, Player sender)
    {
        switch (packet.m_packetType)
        {
            case ComputerCraftPacket.ComputerChanged:
            {
                readDescription(packet.m_dataNBT);
                break;
            }
        }
    }
}
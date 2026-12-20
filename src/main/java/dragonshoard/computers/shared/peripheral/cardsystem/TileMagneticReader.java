package dan200.computercraft.shared.peripheral.cardsystem;

import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.shared.peripheral.common.TilePeripheralBase;
import dan200.computercraft.shared.registry.ItemRegistration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

public class TileMagneticReader extends TilePeripheralBase
{
    public static final int MAX_DATA_LENGTH = 100;
    public static final int MAX_LABEL_LENGTH = 20;

    public static final int STATE_OFF = 0;
    public static final int STATE_IDLE = 1;
    public static final int STATE_READ_WAIT = 2;
    public static final int STATE_WRITE_WAIT = 3;
    public static final int STATE_WRITE = 4;

    private final Set<IComputerAccess> m_computers = new HashSet<>();

    private String m_writeData;
    private String m_writeLabel;

    private boolean m_insertCardLight;
    private boolean m_stateUpdateRequired = true;

    private final MagneticReaderPeripheral m_peripheral;

    public TileMagneticReader(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);

        m_peripheral = new MagneticReaderPeripheral(this);
    }

    // ---------------------------------------------------------------------
    // Peripheral
    // ---------------------------------------------------------------------

    @Nullable
    @Override
    public IPeripheral getPeripheral(Direction side)
    {
        return m_peripheral;
    }

    public synchronized void attach(IComputerAccess computer)
    {
        m_computers.add(computer);
        m_stateUpdateRequired = true;
    }

    public synchronized void detach(IComputerAccess computer)
    {
        m_computers.remove(computer);

        if (m_computers.isEmpty())
        {
            m_writeData = null;
            m_writeLabel = null;
        }

        m_stateUpdateRequired = true;
    }

    // ---------------------------------------------------------------------
    // Lua methods
    // ---------------------------------------------------------------------

    public synchronized Object[] beginWrite(Object[] arguments)
        throws dan200.computercraft.api.lua.LuaException
    {
        if (arguments.length != 2)
        {
            throw new dan200.computercraft.api.lua.LuaException(
                "Expected two arguments"
            );
        }

        if (!(arguments[0] instanceof String)
            || !(arguments[1] instanceof String))
        {
            throw new dan200.computercraft.api.lua.LuaException(
                "Expected string"
            );
        }

        if (m_writeData != null)
        {
            throw new dan200.computercraft.api.lua.LuaException(
                "Already writing"
            );
        }

        String data = (String)arguments[0];
        String label = (String)arguments[1];

        if (data.length() > MAX_DATA_LENGTH)
        {
            throw new dan200.computercraft.api.lua.LuaException(
                "Max data length is " + MAX_DATA_LENGTH + " chars"
            );
        }

        if (label.length() > MAX_LABEL_LENGTH)
        {
            throw new dan200.computercraft.api.lua.LuaException(
                "Max label length is " + MAX_LABEL_LENGTH + " chars"
            );
        }

        m_writeData = data;
        m_writeLabel = label;
        m_stateUpdateRequired = true;

        return new Object[] { true };
    }

    public synchronized void cancelWrite()
    {
        m_writeData = null;
        m_writeLabel = null;
        m_stateUpdateRequired = true;
    }

    public synchronized boolean isWaiting()
    {
        return m_writeData != null;
    }

    public synchronized void setInsertCardLight(Object[] arguments)
    {
        if (arguments.length == 1 && arguments[0] instanceof Boolean)
        {
            m_insertCardLight = (Boolean)arguments[0];
            m_stateUpdateRequired = true;
        }
    }

    // ---------------------------------------------------------------------
    // State updates
    // ---------------------------------------------------------------------

    @Override
    public synchronized void update()
    {
        super.update();

        if (level == null || level.isClientSide)
        {
            return;
        }

        if (m_stateUpdateRequired)
        {
            m_stateUpdateRequired = false;
            updateVisualState();
        }
    }

    private void updateVisualState()
    {
        int newState;

        if (m_computers.isEmpty())
        {
            newState = STATE_OFF;
        }
        else if (m_writeData != null)
        {
            newState = m_insertCardLight
                ? STATE_WRITE_WAIT
                : STATE_WRITE;
        }
        else
        {
            newState = m_insertCardLight
                ? STATE_READ_WAIT
                : STATE_IDLE;
        }

        setAnim(newState);
    }

    // ---------------------------------------------------------------------
    // Card interaction
    // ---------------------------------------------------------------------

    @Override
    public synchronized boolean onActivate(
        Player player,
        Direction side,
        float hitX,
        float hitY,
        float hitZ
    )
    {
        if (level == null)
        {
            return false;
        }

        ItemStack held = player.getMainHandItem();

        if (!held.is(ItemRegistration.MAGNETIC_CARD.get()))
        {
            return false;
        }

        if (level.isClientSide)
        {
            return true;
        }

        String oldData = "";

        if (held.hasTag())
        {
            oldData = held.getTag().getString("data");
        }

        if (m_writeData != null)
        {
            held.getOrCreateTag().putString("data", m_writeData);
            held.getOrCreateTag().putString("line1", m_writeLabel);

            for (IComputerAccess computer : m_computers)
            {
                computer.queueEvent(
                    "mag_write_done",
                    new Object[] {
                        computer.getAttachmentName(),
                        oldData
                    }
                );
            }

            m_writeData = null;
            m_writeLabel = null;
            m_stateUpdateRequired = true;
        }
        else
        {
            for (IComputerAccess computer : m_computers)
            {
                computer.queueEvent(
                    "mag_swipe",
                    new Object[] {
                        oldData,
                        computer.getAttachmentName()
                    }
                );
            }
        }

        return true;
    }
}
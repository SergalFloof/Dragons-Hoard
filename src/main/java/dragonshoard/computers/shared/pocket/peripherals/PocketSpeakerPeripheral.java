package dragonshoard.computers.shared.pocket.peripherals;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.peripheral.speaker.SpeakerPeripheral;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class PocketSpeakerPeripheral extends SpeakerPeripheral
{
    private Level m_world;
    private BlockPos m_position;

    PocketSpeakerPeripheral()
    {
        super();
        m_world = null;
        m_position = BlockPos.ZERO;
    }

    void setLocation(Level world, double x, double y, double z)
    {
        m_position = BlockPos.containing(x, y, z);

        if (m_world != world)
        {
            m_world = world;
        }
    }

    @Override
    public Level getWorld()
    {
        return m_world;
    }

    @Override
    public BlockPos getPos()
    {
        if (m_world != null)
        {
            return m_position;
        }

        return null;
    }

    @Override
    public boolean equals(IPeripheral other)
    {
        // Each pocket computer has its own speaker peripheral.
        return other instanceof PocketSpeakerPeripheral;
    }
}
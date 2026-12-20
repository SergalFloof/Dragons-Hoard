package dragonshoard.computers.shared.pocket.peripherals;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.peripheral.modem.WirelessModemPeripheral;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;

public class PocketModemPeripheral extends WirelessModemPeripheral
{
    private Level m_world;
    private Vec3 m_position;

    public PocketModemPeripheral(boolean advanced)
    {
        super(advanced);
        m_world = null;
        m_position = new Vec3(0.0, 0.0, 0.0);
    }

    public void setLocation(Level world, double x, double y, double z)
    {
        m_position = new Vec3(x, y, z);

        if (m_world != world)
        {
            m_world = world;
            switchNetwork();
        }
    }

    @Nonnull
    @Override
    public Level getWorld()
    {
        return m_world;
    }

    @Nonnull
    @Override
    public Vec3 getPosition()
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
        return other instanceof PocketModemPeripheral;
    }
}
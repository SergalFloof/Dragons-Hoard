package dragonshoard.computers.shared.peripheral.modem;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.network.IPacketNetwork;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class WirelessModemPeripheral extends ModemPeripheral
{
    private final boolean m_advanced;

    public WirelessModemPeripheral(boolean advanced)
    {
        m_advanced = advanced;
    }

    @Override
    public boolean isInterdimensional()
    {
        return m_advanced;
    }

    @Override
    public double getRange()
    {
        if (m_advanced)
        {
            return (double) Integer.MAX_VALUE;
        }

        Level world = getWorld();

        if (world != null)
        {
            Vec3 position = getPosition();

            double minRange = DragonsComputers.modem_range;
            double maxRange = DragonsComputers.modem_highAltitudeRange;

            if (world.isRaining() && world.isThundering())
            {
                minRange = DragonsComputers.modem_rangeDuringStorm;
                maxRange = DragonsComputers.modem_highAltitudeRangeDuringStorm;
            }

            if (position.y() > 96.0 && maxRange > minRange)
            {
                return minRange + (position.y() - 96.0)
                    * ((maxRange - minRange)
                    / ((world.getMaxBuildHeight() - 1) - 96.0));
            }

            return minRange;
        }

        return 0.0;
    }

    @Override
    protected IPacketNetwork getNetwork()
    {
        return WirelessNetwork.getUniversal();
    }
}
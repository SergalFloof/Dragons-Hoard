
package buildcraft.lib.mj;

import dragonshoard.api.mj.IMjConnector;
import dragonshoard.api.mj.IMjReadable;
import dragonshoard.api.mj.IMjReceiver;
import dragonshoard.api.mj.MjBattery;

public class MjBatteryReceiver implements IMjReceiver, IMjReadable {
    private final MjBattery battery;

    public MjBatteryReceiver(MjBattery battery) {
        this.battery = battery;
    }

    @Override
    public boolean canConnect(IMjConnector other) {
        return true;
    }

    @Override
    public long getPowerRequested() {
        return battery.getCapacity() - battery.getStored();
    }

    @Override
    public long receivePower(long microJoules, boolean simulate) {
        return battery.addPowerChecking(microJoules, simulate);
    }

    @Override
    public long getStored() {
        return battery.getStored();
    }

    @Override
    public long getCapacity() {
        return battery.getCapacity();
    }
}

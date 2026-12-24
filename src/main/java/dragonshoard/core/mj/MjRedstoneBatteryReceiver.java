package buildcraft.lib.mj;

import dragonshoard.api.mj.IMjRedstoneReceiver;
import dragonshoard.api.mj.MjBattery;

public class MjRedstoneBatteryReceiver extends MjBatteryReceiver implements IMjRedstoneReceiver {

    public MjRedstoneBatteryReceiver(MjBattery battery) {
        super(battery);
    }
}
package dragonshoard.computers.shared.peripheral;

import net.minecraft.util.StringRepresentable;

public enum PeripheralType implements StringRepresentable
{
    DiskDrive("disk_drive"),
    Printer("printer"),
    Monitor("monitor"),
    AdvancedMonitor("advanced_monitor"),
    WirelessModem("wireless_modem"),
    WiredModem("wired_modem"),
    Cable("cable"),
    WiredModemWithCable("wired_modem_with_cable"),
    AdvancedModem("advanced_modem"),
    Speaker("speaker"),
    RFIDReader("rfid_reader"),
    RFIDWriter("rfid_writer"),
    MagneticReader("magnetic_reader"),
    LANNIC("lan_nic");

    private final String name;

    PeripheralType(String name)
    {
        this.name = name;
    }

    @Override
    public String getSerializedName()
    {
        return name;
    }

    @Override
    public String toString()
    {
        return getSerializedName();
    }
}
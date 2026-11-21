package dragonshoard.binnie.core.machines;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.core.machines.MachineUtil;
import net.minecraft.world.Container;
import net.minecraft.nbt.CompoundTag;

public class MachineComponent implements INbtReadable, INbtWritable {

    private IMachine machine;

    public MachineComponent(IMachine machine) {
        this.machine = machine;
        machine.addComponent(this);
    }

    public IMachine getMachine() {
        return this.machine;
    }

    public void setMachine(IMachine machine) {
        this.machine = machine;
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        return nbt;
    }

    public void onUpdate() {
    }

    public Class<?>[] getComponentInterfaces() {
        Class<?>[] componentInterfaces =
                Binnie.MACHINE.getComponentInterfaces(this.getClass());

        if (componentInterfaces == null) {
            return new Class<?>[0];
        }

        return componentInterfaces;
    }

    public void onInventoryUpdate() {
    }

    public MachineUtil getUtil() {
        return this.getMachine().getMachineUtil();
    }

    public void onDestruction() {
    }

    public Container getInventory() {
        return this.getMachine().getInterface(Container.class);
    }
}
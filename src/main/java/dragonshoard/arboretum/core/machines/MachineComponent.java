package dragonshoard.arboretum.core.machines;

import net.minecraft.world.Container;
import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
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
        ManagerMachine manager =
                ForestryManagerBase.getManager(ManagerMachine.class);

        Class<?>[] componentInterfaces =
                manager.getComponentInterfaces(this.getClass());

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
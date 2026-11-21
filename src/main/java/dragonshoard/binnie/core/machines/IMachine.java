package dragonshoard.binnie.core.machines;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;

import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.MachineUtil;

import java.util.Collection;

public interface IMachine extends IOwnable {

    void addComponent(MachineComponent component);

    MachineUtil getMachineUtil();

    @Nullable
    <T> T getInterface(Class<T> type);

    void markDirty();

    Level getWorld();

    BlockEntity getTileEntity();

    <T> Collection<T> getInterfaces(Class<T> type);

    MachinePackage getPackage();
}
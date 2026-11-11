
package dragonshoard.forestry.core.circuits;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

import dragonshoard.forestry.api.circuits.ICircuitLibrary;

public class CircuitLibrary extends SavedData implements ICircuitLibrary {

    public CircuitLibrary() {
    }

    public static CircuitLibrary load(CompoundTag tag) {
        return new CircuitLibrary();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return tag;
    }
}

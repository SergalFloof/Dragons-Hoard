
package dragonshoard.arboretum.core.circuits;

import dragonshoard.arboretum.api.circuits.ICircuitLibrary;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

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

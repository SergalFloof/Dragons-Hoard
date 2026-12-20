
package dragonshoard.arboretum.core.genetics;

import dragonshoard.arboretum.api.genetics.IEffectData;
import net.minecraft.nbt.CompoundTag;

public class EffectData implements IEffectData {

    private final int[] intData;
    private final boolean[] boolData;

    public EffectData(int intSize, int boolSize) {
        this.intData = new int[intSize];
        this.boolData = new boolean[boolSize];
    }

    @Override
    public void setInteger(int index, int val) {
        intData[index] = val;
    }

    @Override
    public void setBoolean(int index, boolean val) {
        boolData[index] = val;
    }

    @Override
    public int getInteger(int index) {
        return intData[index];
    }

    @Override
    public boolean getBoolean(int index) {
        return boolData[index];
    }

    public int getIntSize() {
        return intData.length;
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        return nbt;
    }
}

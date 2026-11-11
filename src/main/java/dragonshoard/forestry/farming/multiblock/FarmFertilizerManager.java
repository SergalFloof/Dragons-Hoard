
package dragonshoard.forestry.farming.multiblock;

import net.minecraft.nbt.CompoundTag;

import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.core.network.IStreamable;
import dragonshoard.forestry.core.network.PacketBufferForestry;

public class FarmFertilizerManager implements INbtWritable, INbtReadable, IStreamable {

    private static final int BUFFER_FERTILIZER = 200;

    private int storedFertilizer;

    public FarmFertilizerManager() {
        storedFertilizer = 0;
    }

    public boolean hasFertilizer(IFarmInventoryInternal inventory, int amount) {
        if (inventory.getFertilizerValue() < 0) {
            return true;
        }

        return storedFertilizer >= amount;
    }

    public void removeFertilizer(IFarmInventoryInternal inventory, int amount) {
        if (inventory.getFertilizerValue() < 0) {
            return;
        }

        storedFertilizer -= amount;

        if (storedFertilizer < 0) {
            storedFertilizer = 0;
        }
    }

    public boolean maintainFertilizer(IFarmInventoryInternal inventory) {
        if (storedFertilizer <= BUFFER_FERTILIZER) {
            int fertilizerValue = inventory.getFertilizerValue();

            if (fertilizerValue < 0) {
                storedFertilizer += 2000;
            } else if (inventory.useFertilizer()) {
                storedFertilizer += fertilizerValue;
            }
        }

        return storedFertilizer > 0;
    }

    @Override
    public void readFromNBT(CompoundTag data) {
        storedFertilizer = data.getInt("StoredFertilizer");
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag data) {
        data.putInt("StoredFertilizer", storedFertilizer);
        return data;
    }

    public int getStoredFertilizerScaled(IFarmInventoryInternal inventory, int scale) {
        if (storedFertilizer == 0) {
            return 0;
        }

        return storedFertilizer * scale
                / (inventory.getFertilizerValue() + BUFFER_FERTILIZER);
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        data.writeVarInt(storedFertilizer);
    }

    @Override
    public void readData(PacketBufferForestry data) {
        storedFertilizer = data.readVarInt();
    }
}

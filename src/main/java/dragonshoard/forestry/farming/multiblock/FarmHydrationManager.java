
package dragonshoard.forestry.farming.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.core.network.IStreamable;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.tiles.IClimatised;
import dragonshoard.forestry.farming.gui.IFarmLedgerDelegate;

public class FarmHydrationManager implements IFarmLedgerDelegate, INbtWritable, INbtReadable, IStreamable {

    private static final int DELAY_HYDRATION = 100;
    private static final float RAINFALL_MODIFIER_MAX = 15.0f;
    private static final float RAINFALL_MODIFIER_MIN = 0.5f;

    private final IClimatised climatised;

    private int hydrationDelay = 0;
    private int ticksSinceRainfall = 0;

    public FarmHydrationManager(IClimatised climatised) {
        this.climatised = climatised;
    }

    public void updateServer(Level level, BlockPos coordinates) {
        if (level.isRainingAt(coordinates.above())) {
            if (hydrationDelay > 0) {
                hydrationDelay--;
            } else {
                ticksSinceRainfall = 0;
            }
        } else {
            hydrationDelay = DELAY_HYDRATION;

            if (ticksSinceRainfall < Integer.MAX_VALUE) {
                ticksSinceRainfall++;
            }
        }
    }

    @Override
    public float getHydrationModifier() {
        return getHydrationTempModifier()
                * getHydrationHumidModifier()
                * getHydrationRainfallModifier();
    }

    @Override
    public float getHydrationTempModifier() {
        float temperature = climatised.getExactTemperature();
        return temperature > 0.8f ? temperature : 0.8f;
    }

    @Override
    public float getHydrationHumidModifier() {
        float modifier = 1.0f / climatised.getExactHumidity();
        return modifier < 2.0f ? modifier : 2.0f;
    }

    @Override
    public float getHydrationRainfallModifier() {
        float modifier = (float) ticksSinceRainfall / 24000;

        if (modifier <= RAINFALL_MODIFIER_MIN) {
            return RAINFALL_MODIFIER_MIN;
        } else if (modifier >= RAINFALL_MODIFIER_MAX) {
            return RAINFALL_MODIFIER_MAX;
        } else {
            return modifier;
        }
    }

    @Override
    public double getDrought() {
        return Math.round((double) ticksSinceRainfall / 24000 * 10) / 10.0;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putInt("HydrationDelay", hydrationDelay);
        tag.putInt("TicksSinceRainfall", ticksSinceRainfall);
        return tag;
    }

    @Override
    public void writeData(PacketBufferForestry data) {
        data.writeVarInt(hydrationDelay);
        data.writeVarInt(ticksSinceRainfall);
    }

    @Override
    public void readData(PacketBufferForestry data) {
        hydrationDelay = data.readVarInt();
        ticksSinceRainfall = data.readVarInt();
    }

    @Override
    public void readFromNBT(CompoundTag tag) {
        hydrationDelay = tag.getInt("HydrationDelay");
        ticksSinceRainfall = tag.getInt("TicksSinceRainfall");
    }
}

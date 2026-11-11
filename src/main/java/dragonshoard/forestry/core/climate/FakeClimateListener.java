
package dragonshoard.forestry.core.climate;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import dragonshoard.forestry.api.climate.IClimateListener;
import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;

public class FakeClimateListener implements IClimateListener {

    public static final FakeClimateListener INSTANCE = new FakeClimateListener();

    private FakeClimateListener() {
    }

    @Override
    public IClimateState getClimateState() {
        return AbsentClimateState.INSTANCE;
    }

    @Override
    public void updateClientSide(boolean spawnParticles) {
    }

    @Override
    public void setClimateState(IClimateState climateState) {
    }

    @Override
    public Biome getBiome() {
        return null;
    }

    @Override
    public EnumTemperature getTemperature() {
        return EnumTemperature.NORMAL;
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.NORMAL;
    }

    @Override
    public float getExactTemperature() {
        return 0.0F;
    }

    @Override
    public float getExactHumidity() {
        return 0.0F;
    }

    @Override
    public void syncToClient() {
    }

    @Override
    public void syncToClient(ServerPlayer player) {
    }

    @Override
    public BlockPos getCoordinates() {
        return BlockPos.ZERO;
    }

    @Override
    public Level getWorldObj() {
        return null;
    }

    @Override
    public void markLocatableDirty() {
    }
}

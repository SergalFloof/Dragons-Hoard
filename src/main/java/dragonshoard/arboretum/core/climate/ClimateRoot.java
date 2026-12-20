
package dragonshoard.arboretum.core.climate;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.climate.ClimateCapabilities;
import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.api.climate.IClimateManager;
import dragonshoard.arboretum.api.climate.IClimateProvider;
import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.api.climate.IWorldClimateHolder;
import dragonshoard.arboretum.core.DefaultClimateProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;

public class ClimateRoot implements IClimateManager {

	private static final ClimateRoot INSTANCE = new ClimateRoot();

	public static ClimateRoot getInstance() {
		return INSTANCE;
	}

	@Nullable
	@Override
	public IClimateListener getListener(Level level, BlockPos pos) {
		BlockEntity blockEntity = level.getBlockEntity(pos);

		if (blockEntity == null) {
			return null;
		}

		return blockEntity.getCapability(ClimateCapabilities.CLIMATE_LISTENER)
				.resolve()
				.orElse(null);
	}

	@Override
	public IClimateProvider getDefaultClimate(Level level, BlockPos pos) {
		return new DefaultClimateProvider(level, pos);
	}

	@Override
	public IClimateState getState(Level level, BlockPos pos) {
		return getWorldClimate(level).getState(pos);
	}


	@Override
	public IClimateState getBiomeState(Level level, BlockPos pos) {
		Biome biome = level.getBiome(pos).value();
		return ClimateStateHelper.of(
				biome.getBaseTemperature(),
				biome.getModifiedClimateSettings().downfall()
				);
	}


	@Override
	public IWorldClimateHolder getWorldClimate(Level level) {
		if (level instanceof ServerLevel serverLevel) {
			WorldClimateHolder holder = serverLevel.getDataStorage().computeIfAbsent(
					WorldClimateHolder::load,
					WorldClimateHolder::new,
					WorldClimateHolder.NAME
					);

			holder.setWorld(level);
			return holder;
		}

		WorldClimateHolder holder = new WorldClimateHolder();
		holder.setWorld(level);
		return holder;
	}



}

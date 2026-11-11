
package dragonshoard.forestry.core.climate;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;

import dragonshoard.forestry.api.climate.ClimateCapabilities;
import dragonshoard.forestry.api.climate.IClimateListener;
import dragonshoard.forestry.api.climate.IClimateManager;
import dragonshoard.forestry.api.climate.IClimateProvider;
import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.api.climate.IWorldClimateHolder;
import dragonshoard.forestry.core.DefaultClimateProvider;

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

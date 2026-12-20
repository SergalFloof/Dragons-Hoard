package dragonshoard.arboretum.api.botany.gardening;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface IBlockSoil {
	EnumAcidity getPH(Level level, BlockPos pos);

	EnumMoisture getMoisture(Level level, BlockPos pos);

	EnumSoilType getType(Level level, BlockPos pos);

	boolean fertilise(Level level, BlockPos pos, EnumSoilType soilType);

	boolean degrade(Level level, BlockPos pos, EnumSoilType soilType);

	boolean setPH(Level level, BlockPos pos, EnumAcidity acidity);

	boolean setMoisture(Level level, BlockPos pos, EnumMoisture moisture);

	boolean resistsWeeds(Level level, BlockPos pos);
}

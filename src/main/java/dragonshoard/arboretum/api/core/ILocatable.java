package dragonshoard.arboretum.api.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Interface for things, that have a location.
 * Must not be named "getWorld" and "getPos" to avoid
 * SpecialSource issue https://github.com/md-5/SpecialSource/issues/12
 */
public interface ILocatable {
	BlockPos getCoordinates();

	Level getWorldObj();
}
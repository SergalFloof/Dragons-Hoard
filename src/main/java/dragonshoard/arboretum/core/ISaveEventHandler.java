package dragonshoard.arboretum.core;

import net.minecraft.world.level.Level;

public interface ISaveEventHandler {

	void onWorldLoad(Level level);

	void onWorldUnload(Level level);

	void onWorldSave(Level level);

}

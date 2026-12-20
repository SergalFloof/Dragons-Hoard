package dragonshoard.arboretum.apiculture;



import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.core.ISaveEventHandler;
import net.minecraft.world.level.Level;

public class SaveEventHandlerApiculture implements ISaveEventHandler {

	@Override
	public void onWorldLoad(Level level) {
		BeeManager.beeRoot.resetBeekeepingMode();
	}

	@Override
	public void onWorldSave(Level level) {
	}

	@Override
	public void onWorldUnload(Level level) {
	}

}

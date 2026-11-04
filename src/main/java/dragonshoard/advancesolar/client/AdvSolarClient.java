package dragonshoard.advancesolar.client;


import dragonshoard.DragonsHoard;
import dragonshoard.advancesolar.util.AdvancedSolarPanels;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;

/** Client-only setup: registers this addon's custom gauge styles for the dynamic GUIs. */
@Mod.EventBusSubscriber(modid = DragonsHoard.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AdvSolarClient {
	private AdvSolarClient() {
	}

	
}

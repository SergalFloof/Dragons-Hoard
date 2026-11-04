package dragonshoard.advancesolar.util;

import dragonshoard.registry.AE2;

import net.minecraftforge.eventbus.api.IEventBus;
//import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

//@Mod(AdvancedSolarPanels.MODID)
public class AdvancedSolarPanels {

    public static final String MODID = "dragons_hoard";

    public AdvancedSolarPanels() {
        IEventBus modEventBus =
                FMLJavaModLoadingContext.get().getModEventBus();

        AE2.register(modEventBus);
    }
}
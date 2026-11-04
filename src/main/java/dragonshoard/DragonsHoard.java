package dragonshoard;

import dragonshoard.ae2.item.AETItems;
import dragonshoard.registry.AE2;
import dragonshoard.registry.CMD;
import dragonshoard.registry.CreativeTabs;
import net.minecraft.core.registries.BuiltInRegistries;
//import dragonshoard.registry.Particles;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DragonsHoard.MOD_ID)
public class DragonsHoard {

    public static final String MOD_ID = "dragons_hoard";

   

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
    
    private void checkCreativeTab(FMLLoadCompleteEvent event) {
        boolean registered = BuiltInRegistries.CREATIVE_MODE_TAB
                .getOptional(id("item_group"))
                .isPresent();

        System.out.println(
                "[DragonsHoard] Creative tab registered: " + registered
        );
    }

    public DragonsHoard() {
    	System.out.println("DRAGONS HOARD MAIN CLASS LOADED");
        IEventBus modEventBus =
                FMLJavaModLoadingContext.get().getModEventBus();

        AE2.register(modEventBus);
        //Particles.register(modEventBus);
        
        CMD.register();

        CreativeTabs.register(modEventBus);
        modEventBus.addListener(this::checkCreativeTab);

        AETItems.init();
    }
    
 
}
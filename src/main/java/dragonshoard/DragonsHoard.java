package dragonshoard;

import dragonshoard.arboretum.Arboretum;
import dragonshoard.computers.DragonsComputers;
import dragonshoard.config.Configurations;
import dragonshoard.core.marker.MarkerCache;
import dragonshoard.core.marker.MarkerCacheEvents;
import dragonshoard.core.marker.PathCache;
import dragonshoard.core.marker.VolumeCache;
import dragonshoard.misc.chunkloader.event.ChunkLoaderEvents;
import dragonshoard.misc.chunkloader.fuel.ChunkLoaderFuels;
import dragonshoard.misc.chunkloader.menu.ChunkLoaderMenus;
import dragonshoard.misc.tank.menu.TankMenus;
import dragonshoard.misc.pipes.core.PipeSystem;
import dragonshoard.registry.AE2;
import dragonshoard.registry.BlockEntityReg;
import dragonshoard.registry.BlockReg;
import dragonshoard.registry.MusicDiscModule;
import dragonshoard.registry.CreativeTabs;
import dragonshoard.registry.FacadeItems;
import net.minecraft.core.registries.BuiltInRegistries;
//import dragonshoard.registry.Particles;
import dragonshoard.core.network.MessageContainer;
import dragonshoard.core.network.MessageManager;
import dragonshoard.core.network.MessageMarker;
import dragonshoard.core.network.MessageUpdateTile;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

@Mod(DragonsHoard.MOD_ID)
public class DragonsHoard {

    public static final String MOD_ID = "dragons_hoard";
    
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(MessageManager::fmlPostInit);
    }

   

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
    
    private void checkCreativeTab(FMLLoadCompleteEvent event) {
        boolean registered = BuiltInRegistries.CREATIVE_MODE_TAB
                .getOptional(id("item_group"))
                .isPresent();
    }

    public DragonsHoard() {
    	
    	ModLoadingContext.get().registerConfig(
    	        ModConfig.Type.COMMON,
    	        Configurations.SPEC
    	);
    	
        IEventBus modEventBus =
                FMLJavaModLoadingContext.get().getModEventBus();
        
     // Register marker connection caches.
        MarkerCache.registerCache(VolumeCache.INSTANCE);
        MarkerCache.registerCache(PathCache.INSTANCE);
        MarkerCache.postInit();
        MinecraftForge.EVENT_BUS.register(new MarkerCacheEvents());
        
     // Register BuildCraft network messages.
        MessageMarker.register();
        MessageUpdateTile.register();
        MessageContainer.register();

        // Finalize network channels during common setup.
        modEventBus.addListener(this::commonSetup);
        
        
     // Initialize BuildCraft pipe APIs and definitions.
        PipeSystem.initialize();
        
     // Core block registrations
        BlockReg.register(modEventBus);
        BlockEntityReg.register(modEventBus);
        FacadeItems.register(modEventBus);
        ChunkLoaderMenus.register(modEventBus);
        TankMenus.register(modEventBus);

        if (ModList.get().isLoaded("ae2")) {
            AE2.register(modEventBus);
            modEventBus.addListener(this::checkCreativeTab);

        } 

        // Standalone registrations do not require Applied Energistics 2.
        MusicDiscModule.register();
        CreativeTabs.register(modEventBus);
        
        MinecraftForge.EVENT_BUS.register(new ChunkLoaderEvents());
        modEventBus.addListener(ChunkLoaderFuels::onConfigEvent);

        // Initialize Forestry as part of Dragons Hoard.
        new Arboretum(modEventBus);
        
     // Initialize ComputerCraft as part of Dragons Hoard.
        new DragonsComputers();
    }
    
 
}
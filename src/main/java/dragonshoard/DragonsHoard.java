package dragonshoard;

import dragonshoard.arboretum.Arboretum;
import dragonshoard.computers.DragonsComputers;
import dragonshoard.pistons.MorePistons;
import dragonshoard.pistons.reference.Configurations;
import dragonshoard.registry.AE2;
import dragonshoard.registry.CMD;
import dragonshoard.registry.CreativeTabs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DragonsHoard.MOD_ID)
public class DragonsHoard {

    public static final String MOD_ID = "dragons_hoard";

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    private void checkCreativeTab(FMLLoadCompleteEvent event) {
        BuiltInRegistries.CREATIVE_MODE_TAB.getOptional(id("item_group")).isPresent();
    }

    public DragonsHoard() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register the integrated More Pistons feature under Dragons-Hoard.
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                Configurations.SPEC,
                "dragons_hoard-pistons.toml"
        );
        MorePistons.register(modEventBus);

        if (ModList.get().isLoaded("ae2")) {
            AE2.register(modEventBus);
            modEventBus.addListener(this::checkCreativeTab);
        }

        CMD.register();
        CreativeTabs.register(modEventBus);

        new Arboretum(modEventBus);
        new DragonsComputers();
    }
}

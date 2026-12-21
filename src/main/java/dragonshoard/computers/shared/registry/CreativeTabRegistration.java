package dragonshoard.computers.shared.registry;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.util.CreativeTabMain;
import dragonshoard.computers.shared.util.CreativeTabTreasure;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CreativeTabRegistration
{
    public static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(
            Registries.CREATIVE_MODE_TAB,
            DragonsComputers.MOD_ID
        );

    public static final RegistryObject<CreativeModeTab> MAIN =
        TABS.register("main", CreativeTabMain::create);

    public static final RegistryObject<CreativeModeTab> TREASURE =
        TABS.register("treasure", CreativeTabTreasure::create);

    private CreativeTabRegistration()
    {
    }

    public static void register(IEventBus eventBus)
    {
        TABS.register(eventBus);
    }
}
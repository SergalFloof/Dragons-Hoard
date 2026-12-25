package dragonshoard.registry;

import dragonshoard.DragonsHoard;
import dragonshoard.misc.facades.item.ItemPluggableFacade;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class FacadeItems {

    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(
            ForgeRegistries.ITEMS,
            DragonsHoard.MOD_ID
        );

    public static final RegistryObject<ItemPluggableFacade> FACADE =
        ITEMS.register(
            "facade",
            () -> new ItemPluggableFacade("item.plug.facade")
        );

    private FacadeItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
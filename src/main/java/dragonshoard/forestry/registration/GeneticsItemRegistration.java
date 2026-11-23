
package dragonshoard.forestry.registration;

import java.util.function.Supplier;

import dragonshoard.forestry.core.config.Constants;

import net.minecraft.world.item.Item;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class GeneticsItemRegistration {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    Constants.GENETICS_MOD_ID
            );

    private GeneticsItemRegistration() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static <T extends Item> T register(
            String name,
            T item
    ) {
        ITEMS.register(name, () -> item);
        return item;
    }

    public static <T extends Item> net.minecraftforge.registries.RegistryObject<T> register(
            String name,
            Supplier<? extends T> factory
    ) {
        return ITEMS.register(name, factory);
    }
}


package dragonshoard.registry;

import dragonshoard.DragonsHoard;
import dragonshoard.registry.ModItems;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class CreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(
                    Registries.CREATIVE_MODE_TAB,
                    DragonsHoard.MOD_ID
            );

    public static final RegistryObject<CreativeModeTab> CUSTOM_DISCS =
            CREATIVE_TABS.register(
                    "custom_discs",
                    () -> CreativeModeTab.builder()
                            .title(Component.literal("Custom Discs"))
                            .icon(() -> ModItems.getDiscs().stream()
                                    .findFirst()
                                    .map(RegistryObject::get)
                                    .map(ItemStack::new)
                                    .orElseGet(() ->
                                            new ItemStack(Items.MUSIC_DISC_13)
                                    ))
                            .displayItems((parameters, output) -> {
                                for (RegistryObject<Item> disc
                                        : ModItems.getDiscs()) {
                                    output.accept(disc.get());
                                }
                            })
                            .build()
            );

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}
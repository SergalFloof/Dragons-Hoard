
package dragonshoard.registry;

import java.util.List;

import dragonshoard.DragonsHoard;
import dragonshoard.cmd.datagen.DiscManager.DiscDefinition;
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

    public static final RegistryObject<CreativeModeTab> ITEM_GROUP =
            CREATIVE_TABS.register(
                    "item_group",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable(
                                    "itemGroup.dragons_hoard.item_group"
                            ))
                            .icon(() -> new ItemStack(
                                    AE2.ADVANCED_INSCRIBER_ITEM.get()
                            ))
                            .displayItems((parameters, output) -> {
                                output.accept(AE2.ADVANCED_INSCRIBER_ITEM.get());
                                output.accept(AE2.CRYSTAL_GROWTH_ITEM.get());
                                output.accept(AE2.ITEM_BASIC_SOLAR_PANEL.get());
                                output.accept(AE2.ITEM_ADVANCED_SOLAR_PANEL.get());
                                output.accept(AE2.ITEM_HYBRID_SOLAR_PANEL.get());
                                output.accept(AE2.ITEM_ULTIMATE_SOLAR_PANEL.get());
                                output.accept(AE2.ITEM_QUANTUM_SOLAR_PANEL.get());
                            })
                            .build()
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
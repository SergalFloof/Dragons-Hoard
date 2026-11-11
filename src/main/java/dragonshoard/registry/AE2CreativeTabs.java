package dragonshoard.registry;

import dragonshoard.DragonsHoard;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Creative tab containing items that require Applied Energistics 2. */
public final class AE2CreativeTabs {

    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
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

    private AE2CreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}

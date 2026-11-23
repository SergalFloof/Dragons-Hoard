
package dragonshoard.forestry.genetics;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.genetics.item.GeneticsItems;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CreativeTabGenetics {

    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(
                    Registries.CREATIVE_MODE_TAB,
                    Constants.GENETICS_MOD_ID
            );

    public static final RegistryObject<CreativeModeTab> INSTANCE =
            TABS.register("genetics", () ->
                    CreativeModeTab.builder()
                            .title(Component.translatable(
                                    "genetics.tab.genetics"
                            ))
                            .icon(() -> GeneticsItems.EMPTY_SERUM.get(1))
                            .displayItems((parameters, output) -> {
                                for (GeneticsItems item : GeneticsItems.values()) {
                                    output.accept(item.get(1));
                                }
                            })
                            .build()
            );

    private CreativeTabGenetics() {
    }

    public static void register(final IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}


package dragonshoard.binnie.extratrees;

import dragonshoard.forestry.core.config.Constants;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CreativeTabCarpentry {

    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(
                    Registries.CREATIVE_MODE_TAB,
                    Constants.EXTRA_TREES_MOD_ID
            );

    private static final ResourceLocation CARPENTER_ITEM =
            new ResourceLocation("forestry", "carpenter");

    public static final RegistryObject<CreativeModeTab> INSTANCE =
            TABS.register("carpentry", () ->
                    CreativeModeTab.builder()
                            .title(Component.translatable(
                                    "extratrees.tab.carpentry"
                            ))
                            .icon(() -> new ItemStack(
                                    BuiltInRegistries.ITEM.get(CARPENTER_ITEM)
                            ))
                            .displayItems((parameters, output) -> {
                                for (Item item : BuiltInRegistries.ITEM) {
                                    ResourceLocation itemId =
                                            BuiltInRegistries.ITEM.getKey(item);

                                    if (Constants.EXTRA_TREES_MOD_ID.equals(
                                            itemId.getNamespace())) {
                                        output.accept(item);
                                    }
                                }
                            })
                            .build()
            );

    private CreativeTabCarpentry() {
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}

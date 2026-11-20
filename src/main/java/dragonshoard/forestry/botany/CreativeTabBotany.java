
package dragonshoard.forestry.botany;

import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.botany.registration.BotanyItemRegistration;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CreativeTabBotany {

    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "dragons_hoard");

    public static final RegistryObject<CreativeModeTab> INSTANCE =
            TABS.register("botany", () ->
                    CreativeModeTab.builder()
                            .title(Component.translatable("botany.tab.botany"))
                            .icon(() -> new ItemStack(Items.OXEYE_DAISY))
                            .displayItems((parameters, output) -> {
                                for (var item : BotanyItemRegistration.ITEMS.getEntries()) {
                                    if (item.get() == BotanyItemRegistration.CLAY.get()
                                            || item.get() == BotanyItemRegistration.PIGMENT.get()) {

                                        for (EnumFlowerColor color : EnumFlowerColor.values()) {
                                            ItemStack stack = new ItemStack(item.get());
                                            stack.setDamageValue(color.ordinal());
                                            output.accept(stack);
                                        }
                                    } else {
                                        output.accept(item.get());
                                    }
                                }
                            })
                            .build()
            );

    private CreativeTabBotany() {
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}

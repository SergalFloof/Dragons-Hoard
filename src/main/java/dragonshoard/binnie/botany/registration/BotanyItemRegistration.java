
package dragonshoard.binnie.botany.registration;

import dragonshoard.binnie.botany.CreativeTabBotany;
import dragonshoard.binnie.botany.items.CeramicItems;
import dragonshoard.binnie.botany.items.ItemCeramic;
import dragonshoard.binnie.botany.items.ItemCeramicBrick;
import dragonshoard.binnie.botany.items.ItemClay;
import dragonshoard.binnie.botany.items.ItemPigment;
import dragonshoard.binnie.botany.items.ItemStainedGlass;
import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.item.ItemMisc;
import dragonshoard.binnie.design.items.ItemDesign;

import net.minecraft.world.item.Item;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BotanyItemRegistration {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    Constants.BOTANY_MOD_ID
            );

    /* Ceramic block items */

    public static final RegistryObject<ItemCeramic> CERAMIC =
            ITEMS.register(
                    "ceramic",
                    () -> new ItemCeramic(
                            BotanyBlockRegistration.CERAMIC.get()
                    )
            );

    public static final RegistryObject<ItemDesign> CERAMIC_PATTERN =
            ITEMS.register(
                    "ceramic_pattern",
                    () -> new ItemDesign(
                            BotanyBlockRegistration.CERAMIC_PATTERN.get()
                    )
            );

    public static final RegistryObject<ItemStainedGlass> STAINED_GLASS =
            ITEMS.register(
                    "stained",
                    () -> new ItemStainedGlass(
                            BotanyBlockRegistration.STAINED_GLASS.get()
                    )
            );

    public static final RegistryObject<ItemCeramicBrick> CERAMIC_BRICK =
            ITEMS.register(
                    "ceramic_brick",
                    () -> new ItemCeramicBrick(
                            BotanyBlockRegistration.CERAMIC_BRICK.get()
                    )
            );

    /* Ceramic materials */

    public static final RegistryObject<ItemClay> CLAY =
            ITEMS.register("clay", ItemClay::new);

    public static final RegistryObject<ItemPigment> PIGMENT =
            ITEMS.register("pigment", ItemPigment::new);

    public static final RegistryObject<ItemMisc> CERAMIC_MISC =
            ITEMS.register(
                    "misc_ceramic",
                    () -> new ItemMisc(
                            CreativeTabBotany.INSTANCE,
                            CeramicItems.values(),
                            "misc_ceramic"
                    )
            );

    private BotanyItemRegistration() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}

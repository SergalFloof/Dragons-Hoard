
package dragonshoard.arboretum.registration;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.loot.SetSpeciesNBT;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class LootFunctionRegistration {

    private static final DeferredRegister<LootItemFunctionType> LOOT_FUNCTIONS =
            DeferredRegister.create(
                    Registries.LOOT_FUNCTION_TYPE,
                    Constants.MOD_ID
            );

    public static final RegistryObject<LootItemFunctionType> SET_SPECIES_NBT =
            LOOT_FUNCTIONS.register(
                    "set_species_nbt",
                    () -> new LootItemFunctionType(
                            new SetSpeciesNBT.Serializer()
                    )
            );

    private LootFunctionRegistration() {
    }

    public static void register(IEventBus modEventBus) {
        LOOT_FUNCTIONS.register(modEventBus);
    }
}

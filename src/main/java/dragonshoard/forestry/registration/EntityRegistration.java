
package dragonshoard.forestry.registration;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import dragonshoard.forestry.apiculture.entities.EntityMinecartApiary;
import dragonshoard.forestry.apiculture.entities.EntityMinecartBeehouse;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.lepidopterology.entities.EntityButterfly;

public final class EntityRegistration {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(
                    ForgeRegistries.ENTITY_TYPES,
                    Constants.MOD_ID
            );

    /**
     * Bee house minecart entity.
     */
    public static final RegistryObject<EntityType<EntityMinecartBeehouse>>
            BEEHOUSE_MINECART = ENTITY_TYPES.register(
                    "cart.beehouse",
                    () -> EntityType.Builder.of(
                                    EntityMinecartBeehouse::new,
                                    MobCategory.MISC
                            )
                            .sized(0.98F, 0.7F)
                            .clientTrackingRange(16)
                            .updateInterval(3)
                            .build("cart.beehouse")
            );

    /**
     * Apiary minecart entity.
     */
    public static final RegistryObject<EntityType<EntityMinecartApiary>>
            APIARY_MINECART = ENTITY_TYPES.register(
                    "cart.apiary",
                    () -> EntityType.Builder.of(
                                    EntityMinecartApiary::new,
                                    MobCategory.MISC
                            )
                            .sized(0.98F, 0.7F)
                            .clientTrackingRange(16)
                            .updateInterval(3)
                            .build("cart.apiary")
            );

    /**
     * Butterfly entity.
     */
    public static final RegistryObject<EntityType<EntityButterfly>>
    BUTTERFLY = ENTITY_TYPES.register(
            "butterfly",
            () -> EntityType.Builder.<EntityButterfly>of(
                            (entityType, level) ->
                                    new EntityButterfly(entityType, level),
                            MobCategory.CREATURE
                    )
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(50)
                    .updateInterval(1)
                    .build("butterfly")
    );

    /**
     * Registers Forestry's entity types with the mod event bus.
     */
    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}

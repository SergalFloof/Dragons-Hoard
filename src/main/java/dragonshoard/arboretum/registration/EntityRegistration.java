
package dragonshoard.arboretum.registration;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.lepidopterology.entities.EntityButterfly;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class EntityRegistration {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(
                    ForgeRegistries.ENTITY_TYPES,
                    Constants.MOD_ID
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
        modEventBus.addListener(EntityRegistration::registerAttributes);
    }

    /**
     * Registers the attribute set required by the butterfly's Mob superclass.
     */
    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(
                BUTTERFLY.get(),
                EntityButterfly.createAttributes().build()
        );
    }
}

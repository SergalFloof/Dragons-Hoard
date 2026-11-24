package dragonshoard.binnie.extrabees.registration;

import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.forestry.apiculture.tiles.TileHive;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ExtraBeesBlockEntityRegistration {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(
                    ForgeRegistries.BLOCK_ENTITY_TYPES,
                    "extrabees"
            );

    public static final RegistryObject<BlockEntityType<TileHive>> EXTRA_BEE_HIVE =
            BLOCK_ENTITIES.register(
                    "extra_bee_hive",
                    ExtraBeesBlockEntityRegistration::createExtraBeeHiveType
            );

    private ExtraBeesBlockEntityRegistration() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }

    private static BlockEntityType<TileHive> createExtraBeeHiveType() {
        return BlockEntityType.Builder.<TileHive>of(
                (pos, state) -> new TileHive(
                        EXTRA_BEE_HIVE.get(),
                        pos,
                        state
                ),
                ModuleCore.hive
        ).build(null);
    }
}
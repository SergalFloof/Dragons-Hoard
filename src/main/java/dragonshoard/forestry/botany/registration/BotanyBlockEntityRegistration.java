
package dragonshoard.forestry.botany.registration;


import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.botany.tile.TileCeramic;
import dragonshoard.forestry.botany.tile.TileCeramicBrick;
import dragonshoard.forestry.botany.tile.TileEntityFlower;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BotanyBlockEntityRegistration {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(
                    ForgeRegistries.BLOCK_ENTITY_TYPES,
                    Constants.BOTANY_MOD_ID
            );

    public static final RegistryObject<BlockEntityType<TileCeramic>> TILE_CERAMIC =
            BLOCK_ENTITIES.register("tile_ceramic",
                    BotanyBlockEntityRegistration::createCeramicType);

    public static final RegistryObject<BlockEntityType<TileCeramicBrick>> TILE_CERAMIC_BRICK =
            BLOCK_ENTITIES.register("tile_ceramic_brick",
                    BotanyBlockEntityRegistration::createCeramicBrickType);
    
    public static final RegistryObject<BlockEntityType<TileEntityFlower>> TILE_FLOWER =
            BLOCK_ENTITIES.register(
                    "tile_flower",
                    BotanyBlockEntityRegistration::createFlowerType
            );

    private BotanyBlockEntityRegistration() {
    }

    private static BlockEntityType<TileCeramic> createCeramicType() {
        return BlockEntityType.Builder.<TileCeramic>of(
                (pos, state) -> new TileCeramic(
                        TILE_CERAMIC.get(), pos, state),
                BotanyBlockRegistration.CERAMIC.get()
        ).build(null);
    }

    private static BlockEntityType<TileCeramicBrick> createCeramicBrickType() {
        return BlockEntityType.Builder.<TileCeramicBrick>of(
                (pos, state) -> new TileCeramicBrick(
                        TILE_CERAMIC_BRICK.get(), pos, state),
                BotanyBlockRegistration.CERAMIC_BRICK.get()
        ).build(null);
    }
    
    private static BlockEntityType<TileEntityFlower> createFlowerType() {
        return BlockEntityType.Builder.of(
                (pos, state) -> new TileEntityFlower(
                        TILE_FLOWER.get(),
                        pos,
                        state
                ),
                BotanyBlockRegistration.FLOWER.get()
        ).build(null);
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}

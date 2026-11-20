
package dragonshoard.binnie.botany.registration;

import dragonshoard.binnie.botany.tile.TileCeramic;
import dragonshoard.binnie.botany.tile.TileCeramicBrick;
import dragonshoard.binnie.core.Constants;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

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

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}


package dragonshoard.misc.chunkloader.menu;

import dragonshoard.DragonsHoard;
import dragonshoard.misc.chunkloader.tile.TileChunkLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ChunkLoaderMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(
                    Registries.MENU,
                    DragonsHoard.MOD_ID
            );

    public static final RegistryObject<MenuType<ChunkLoaderMenu>>
            CHUNK_LOADER = MENUS.register(
                    "chunk_loader",
                    () -> IForgeMenuType.create(
                            ChunkLoaderMenus::createChunkLoader
                    )
            );

    private static ChunkLoaderMenu createChunkLoader(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        BlockPos pos = buffer.readBlockPos();

        BlockEntity blockEntity =
                playerInventory.player.level().getBlockEntity(pos);

        if (!(blockEntity instanceof TileChunkLoader tile)) {
            throw new IllegalStateException(
                    "Expected a Chunk Loader at " + pos
            );
        }

        return new ChunkLoaderMenu(
                CHUNK_LOADER.get(),
                containerId,
                playerInventory,
                tile
        );
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    private ChunkLoaderMenus() {
    }
}

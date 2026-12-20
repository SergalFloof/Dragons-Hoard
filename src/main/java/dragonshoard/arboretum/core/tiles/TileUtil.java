package dragonshoard.arboretum.core.tiles;

import dragonshoard.arboretum.core.utils.MigrationHelper;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class TileUtil {

    public static void registerTile(Class<? extends BlockEntity> tileClass, String key) {
        // Block entities are registered through DeferredRegister<BlockEntityType<?>>.
        // Keep this method temporarily for legacy callers and migration tracking.
        MigrationHelper.addTileName(key);
    }

   
}
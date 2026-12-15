package dragonshoard.forestry.core.tiles;

import net.minecraft.world.level.block.entity.BlockEntity;
import dragonshoard.forestry.core.utils.MigrationHelper;

public abstract class TileUtil {

    public static void registerTile(Class<? extends BlockEntity> tileClass, String key) {
        // Block entities are registered through DeferredRegister<BlockEntityType<?>>.
        // Keep this method temporarily for legacy callers and migration tracking.
        MigrationHelper.addTileName(key);
    }

   
}
package dragonshoard.forestry.core.tiles;

import net.minecraft.nbt.CompoundTag;

import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.core.utils.MigrationHelper;

public final class TileEntityDataFixable {

    private TileEntityDataFixable() {
    }

    public static CompoundTag fixTagCompound(CompoundTag compound) {
        String oldName = compound.getString("id")
                .replace("minecraft:", "");

        if (oldName.startsWith("dragonshoard.forestry.")) {
            String remappedName =
                    MigrationHelper.getRemappedTileName(oldName);

            if (remappedName != null) {
                Log.debug(
                        "Replaced old Tile Entity name '{}' with the remapped name '{}'.",
                        oldName,
                        remappedName
                );

                compound.putString("id", remappedName);
            } else {
                Log.error(
                        "Failed to find remapped name for the Tile Entity with the name {}.",
                        oldName
                );
            }
        }

        return compound;
    }
}

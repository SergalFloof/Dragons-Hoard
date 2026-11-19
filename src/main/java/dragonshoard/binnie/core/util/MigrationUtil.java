package dragonshoard.binnie.core.util;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public final class MigrationUtil {

    private static final Map<String, String> remappedTiles = new HashMap<>();

    static {
        addRemappedTile("botany.tile.flower", "botany:tile.flower");
        addRemappedTile("botany.tile.ceramic", "botany:tile.ceramic");
        addRemappedTile("botany.tile.ceramicBrick", "botany:tile.ceramicBrick");
        addRemappedTile("dragonshoard.binnie.tile.metadata", "binniecore:tile.metadata");
        addRemappedTile("dragonshoard.binnie.tile.machine", "binniecore:tile.machine");
        addRemappedTile("extrabees.tile.alveary", "extrabees:tile.alveary");
        addRemappedTile("dragonshoard.binnie.tile.nursery", "extratrees:tile.nursery");
    }

    private MigrationUtil() {
    }

    @Nullable
    public static String getRemappedTile(String oldName) {
        return remappedTiles.get(oldName);
    }

    public static boolean addRemappedTile(String oldName, String newName) {
        if (remappedTiles.containsKey(oldName)) {
            return false;
        }

        remappedTiles.put(oldName, newName);
        return true;
    }
}
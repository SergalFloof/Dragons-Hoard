
package dragonshoard.forestry.arboriculture.commands;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.arboriculture.ITreekeepingMode;
import dragonshoard.forestry.api.arboriculture.TreeManager;

public class TreeModeHelper {

    public String[] getModeNames() {
        List<ITreekeepingMode> treekeepingModes =
                TreeManager.treeRoot.getTreekeepingModes();

        List<String> modeNames = new ArrayList<>(treekeepingModes.size());

        for (ITreekeepingMode mode : treekeepingModes) {
            modeNames.add(mode.getName());
        }

        return modeNames.toArray(new String[0]);
    }

    public String getModeName(Level level) {
        return TreeManager.treeRoot.getTreekeepingMode(level).getName();
    }

    public boolean setMode(Level level, String modeName) {
        ITreekeepingMode mode =
                TreeManager.treeRoot.getTreekeepingMode(modeName);

        if (mode != null) {
            TreeManager.treeRoot.setTreekeepingMode(level, mode);
            return true;
        }

        return false;
    }

    public Iterable<String> getDescription(String modeName) {
        ITreekeepingMode mode =
                TreeManager.treeRoot.getTreekeepingMode(modeName);

        if (mode == null) {
            return Collections.emptyList();
        }

        return mode.getDescription();
    }
}

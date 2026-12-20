package dragonshoard.arboretum.apiculture.commands;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBeekeepingMode;
import net.minecraft.world.level.Level;

public class BeeModeHelper {

    public String[] getModeNames() {
        List<IBeekeepingMode> beekeepingModes =
                BeeManager.beeRoot.getBeekeepingModes();

        List<String> modeNames = new ArrayList<>(beekeepingModes.size());

        for (IBeekeepingMode mode : beekeepingModes) {
            modeNames.add(mode.getName());
        }

        return modeNames.toArray(String[]::new);
    }

    public String getModeName(Level level) {
        return BeeManager.beeRoot.getBeekeepingMode(level).getName();
    }

    public boolean setMode(Level level, String modeName) {
        IBeekeepingMode mode =
                BeeManager.beeRoot.getBeekeepingMode(modeName);

        if (mode != null) {
            BeeManager.beeRoot.setBeekeepingMode(level, mode);
            return true;
        }

        return false;
    }

    public Iterable<String> getDescription(String modeName) {
        IBeekeepingMode mode =
                BeeManager.beeRoot.getBeekeepingMode(modeName);

        if (mode == null) {
            return Collections.emptyList();
        }

        return mode.getDescription();
    }
}
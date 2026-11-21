package dragonshoard.forestry.core.modules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class ForestryManagerBase implements IModuleLifecycle {

    private static final List<ForestryManagerBase> MANAGERS =
            new ArrayList<>();

    protected ForestryManagerBase() {
        MANAGERS.add(this);
    }

    public static List<ForestryManagerBase> getManagers() {
        return Collections.unmodifiableList(MANAGERS);
    }
}
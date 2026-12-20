package dragonshoard.arboretum.core.modules;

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
    
    public static <T extends ForestryManagerBase> T getManager(
            final Class<T> managerClass
    ) {
        for (final ForestryManagerBase manager : MANAGERS) {
            if (managerClass.isInstance(manager)) {
                return managerClass.cast(manager);
            }
        }

        throw new IllegalStateException(
                "No manager registered: " + managerClass.getName()
        );
    }
}
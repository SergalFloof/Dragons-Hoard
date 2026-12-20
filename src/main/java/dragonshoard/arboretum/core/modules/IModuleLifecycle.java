
package dragonshoard.arboretum.core.modules;

/**
 * Lifecycle callbacks for modules and mod components.
 */
public interface IModuleLifecycle {

    default void preInit() {
    }

    default void init() {
    }

    default void postInit() {
    }
}

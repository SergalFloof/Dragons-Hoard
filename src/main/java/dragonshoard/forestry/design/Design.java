
package dragonshoard.forestry.design;

import dragonshoard.forestry.api.design.DesignAPI;
import dragonshoard.forestry.api.design.IDesignManager;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.errors.ErrorStateRegistry;
import dragonshoard.forestry.core.machines.inventory.ValidatorSprite;
import dragonshoard.forestry.design.gui.DesignErrorCode;

import javax.annotation.Nullable;
import java.util.Objects;

/**
 * Initializes and provides access to the design system.
 *
 * This replaces the old Forge @Mod lifecycle with explicit initialization
 * through Forestry's modern initialization process.
 */
public final class Design {

    @Nullable
    private static ValidatorSprite spritePolish;

    @Nullable
    private static IDesignManager designManager;

    private static boolean initialized;

    private Design() {
    }

    public static IDesignManager getDesignManager() {
        return Objects.requireNonNull(
                designManager,
                "The design manager has not been initialized."
        );
    }

    public static ValidatorSprite getSpritePolish() {
        return Objects.requireNonNull(
                spritePolish,
                "The polish validator sprite has not been initialized."
        );
    }

    /**
     * Initializes the design system.
     *
     * Must run before modules register their design systems.
     */
    public static synchronized void initialize() {
        if (initialized) {
            return;
        }

        // Create the design manager first. EnumDesign categories use it
        // during their static initialization.
        designManager = new DesignerManager();
        DesignAPI.manager = designManager;

        // Initialize the polish validator sprites.
        spritePolish = new ValidatorSprite(
                Constants.DESIGN_MOD_ID,
                "validator/polish.0",
                "validator/polish.1"
        );

        // Register the design-specific error states.
        for (DesignErrorCode errorCode : DesignErrorCode.values()) {
            ErrorStateRegistry.registerErrorState(errorCode);
        }

        // Initialize and register all available designs.
        for (EnumDesign design : EnumDesign.values()) {
            designManager.registerDesign(
                    design.ordinal(),
                    design
            );
        }

        initialized = true;
    }
}

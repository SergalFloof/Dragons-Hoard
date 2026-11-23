
package dragonshoard.forestry.core.gui.minecraft;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.render.ForestryResourceManager;
import dragonshoard.forestry.core.render.ForestrySprite;

public enum GUIIcon {
    ARROW_UP("arrow-up"),
    ARROW_DOWN("arrow-down"),
    ARROW_LEFT("arrow-left"),
    ARROW_RIGHT("arrow-right"),
    ARROW_UP_LEFT("arrow-upleft"),
    ARROW_UP_RIGHT("arrow-upright"),
    ARROW_RIGHT_UP("arrow-rightup"),
    ARROW_RIGHT_DOWN("arrow-rightdown"),
    ARROW_DOWN_RIGHT("arrow-downright"),
    ARROW_DOWN_LEFT("arrow-downleft"),
    ARROW_LEFT_DOWN("arrow-leftdown"),
    ARROW_LEFT_UP("arrow-leftup");

    private final String path;
    private ForestrySprite icon;

    GUIIcon(final String path) {
        this.path = path;
    }

    public void register() {
        this.icon = ForestryResourceManager.getInstance()
                .getItemSprite(Constants.CORE_MOD_ID, "gui/" + this.path);
    }

    public ForestrySprite getIcon() {
        return this.icon;
    }
}

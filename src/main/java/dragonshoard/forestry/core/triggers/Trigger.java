
package dragonshoard.forestry.core.triggers;

import net.minecraft.world.level.block.entity.BlockEntity;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;

public abstract class Trigger {

    private final String uid;
    private final String localization;

    protected Trigger(String uid, String textureName) {
        this(uid, uid, textureName);
    }

    protected Trigger(String uid, String localization, String textureName) {
    	this.uid = Constants.MOD_ID + ":" + uid;
        this.localization = localization;
    }

    public String getUniqueTag() {
        return uid;
    }

    public String getDescription() {
        return Translator.translateToLocal("for.trigger." + localization);
    }

    public boolean isTriggerActive(BlockEntity blockEntity) {
        return false;
    }
}

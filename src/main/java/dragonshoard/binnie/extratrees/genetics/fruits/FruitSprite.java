
package dragonshoard.binnie.extratrees.genetics.fruits;

import dragonshoard.forestry.core.config.Constants;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;

public enum FruitSprite {
    TINY,
    SMALL,
    AVERAGE,
    LARGE,
    LARGER,
    PEAR;

    public static final FruitSprite[] VALUES = values();

    private final ResourceLocation location;

    FruitSprite() {
        this.location = new ResourceLocation(
                Constants.EXTRA_TREES_MOD_ID,
                "blocks/fruit/" + name().toLowerCase(Locale.ENGLISH)
        );
    }

    public ResourceLocation getLocation() {
        return this.location;
    }
}

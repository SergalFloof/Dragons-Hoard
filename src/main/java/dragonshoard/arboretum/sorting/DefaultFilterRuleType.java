
package dragonshoard.arboretum.sorting;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IFilterData;
import dragonshoard.arboretum.api.genetics.IFilterRule;
import dragonshoard.arboretum.api.genetics.IFilterRuleType;
import dragonshoard.arboretum.core.render.TextureManagerForestry;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public enum DefaultFilterRuleType implements IFilterRuleType {

    CLOSED(false) {
        @Override
        public boolean isValid(ItemStack itemStack, IFilterData data) {
            return false;
        }
    },

    ANYTHING(false) {
        @Override
        public boolean isValid(ItemStack itemStack, IFilterData data) {
            return true;
        }
    },

    ITEM(false) {
        @Override
        public boolean isValid(ItemStack itemStack, IFilterData data) {
            return !data.isPresent();
        }
    },

    PURE_BREED,
    NOCTURNAL,
    PURE_NOCTURNAL,
    FLYER,
    PURE_FLYER,
    CAVE,
    PURE_CAVE;
    // FIREPROOF and PURE_FIREPROOF were previously disabled.

    private final String uid;
    private final Set<IFilterRule> logic;
    private final boolean isContainer;

    DefaultFilterRuleType() {
        this(true);
    }

    DefaultFilterRuleType(boolean isContainer) {
        this.uid = "dragonshoard.arboretum.default." + name().toLowerCase(Locale.ENGLISH);
        this.logic = new HashSet<>();
        this.isContainer = isContainer;
    }

    public static void init() {
        for (DefaultFilterRuleType rule : values()) {
            AlleleManager.filterRegistry.registerFilter(rule);
        }
    }

    @Override
    public boolean isValid(ItemStack itemStack, IFilterData data) {
        for (IFilterRule rule : logic) {
            if (rule.isValid(itemStack, data)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void addLogic(IFilterRule logic) {
        if (logic == this) {
            throw new IllegalArgumentException();
        }

        this.logic.add(logic);
    }

    @Override
    public boolean isContainer() {
        return isContainer;
    }

    @Override
    public TextureAtlasSprite getSprite() {
        return TextureManagerForestry.getInstance().getDefault(
                "analyzer/" + name().toLowerCase(Locale.ENGLISH)
        );
    }

    @Override
    public ResourceLocation getTextureMap() {
        return TextureManagerForestry.LOCATION_FORESTRY_TEXTURE;
    }

    @Override
    public String getUID() {
        return uid;
    }
}


package dragonshoard.arboretum.lepidopterology;

import java.util.Locale;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IFilterData;
import dragonshoard.arboretum.api.genetics.IFilterRule;
import dragonshoard.arboretum.api.genetics.IFilterRuleType;
import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.EnumFlutterType;
import dragonshoard.arboretum.core.render.TextureManagerForestry;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public enum LepidopterologyFilterRuleType implements IFilterRuleType {

    FLUTTER {
        @Override
        public boolean isValid(ItemStack itemStack, IFilterData data) {
            return data.isPresent();
        }
    },

    BUTTERFLY {
        @Override
        public boolean isValid(ItemStack itemStack, IFilterData data) {
            return data.isPresent()
                    && data.getType() == EnumFlutterType.BUTTERFLY;
        }
    },

    SERUM {
        @Override
        public boolean isValid(ItemStack itemStack, IFilterData data) {
            return data.isPresent()
                    && data.getType() == EnumFlutterType.SERUM;
        }
    },

    CATERPILLAR {
        @Override
        public boolean isValid(ItemStack itemStack, IFilterData data) {
            return data.isPresent()
                    && data.getType() == EnumFlutterType.CATERPILLAR;
        }
    },

    COCOON {
        @Override
        public boolean isValid(ItemStack itemStack, IFilterData data) {
            return data.isPresent()
                    && data.getType() == EnumFlutterType.COCOON;
        }
    };

    private final String uid;

    LepidopterologyFilterRuleType() {
        this.uid = "dragonshoard.arboretum.lepidopterology."
                + name().toLowerCase(Locale.ENGLISH);
    }

    public static void init() {
        for (LepidopterologyFilterRuleType rule : values()) {
            AlleleManager.filterRegistry.registerFilter(rule);
        }
    }

    @Override
    public void addLogic(IFilterRule logic) {
    }

    @Override
    public boolean isContainer() {
        return false;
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
    public String getRootUID() {
        return ButterflyManager.butterflyRoot.getUID();
    }

    @Override
    public String getUID() {
        return uid;
    }
}

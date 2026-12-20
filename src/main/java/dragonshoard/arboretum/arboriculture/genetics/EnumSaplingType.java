
package dragonshoard.arboretum.arboriculture.genetics;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.awt.Color;

import dragonshoard.arboretum.api.arboriculture.EnumGermlingType;
import dragonshoard.arboretum.api.arboriculture.IGermlingModelProvider;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.core.config.Constants;

public enum EnumSaplingType {

    Default,
    Jungle,
    Conifer,
    Fruit,
    Poplar,
    Palm,
    Shrub;

    public IGermlingModelProvider getGermlingModelProvider(
            Color leaf,
            Color wood
    ) {
        return new DefaultGermlingModelProvider(
                this,
                this,
                leaf,
                wood
        );
    }

    private static class DefaultGermlingModelProvider
            implements IGermlingModelProvider {

        private ModelResourceLocation germlingModel;
        private ModelResourceLocation pollenModel;

        private final EnumSaplingType saplingType;
        private final Color leaf;
        private final Color wood;
        private final EnumSaplingType enumSaplingType;

        public DefaultGermlingModelProvider(
                EnumSaplingType enumSaplingType,
                EnumSaplingType saplingType,
                Color leaf,
                Color wood
        ) {
            this.saplingType = saplingType;
            this.wood = wood;
            this.leaf = leaf;
            this.enumSaplingType = enumSaplingType;
        }

        @Override
        public void registerModels(
                Item item,
                IModelManager manager,
                EnumGermlingType type
        ) {
            if (type == EnumGermlingType.SAPLING) {
            	ResourceLocation location = new ResourceLocation(
            	        Constants.ASSETS,
            	        "saplings/tree_" +
            	                enumSaplingType.name().toLowerCase()
            	);

                germlingModel =
                        new ModelResourceLocation(location, "inventory");
            }

            if (type == EnumGermlingType.POLLEN) {
                ResourceLocation location = new ResourceLocation(
                        "forestry",
                        "pollen"
                );

                pollenModel =
                        new ModelResourceLocation(location, "inventory");
            }
        }

        @Override
        public ModelResourceLocation getModel(EnumGermlingType type) {
            if (type == EnumGermlingType.SAPLING) {
                return germlingModel;
            } else if (type == EnumGermlingType.POLLEN) {
                return pollenModel;
            }

            return germlingModel;
        }

        @Override
        public int getSpriteColor(
                EnumGermlingType type,
                int renderPass
        ) {
            return type == EnumGermlingType.SAPLING && renderPass == 0
                    ? wood.getRGB()
                    : leaf.getRGB();
        }
    }
}

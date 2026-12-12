package dragonshoard.forestry.arboriculture.models;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.IGermlingModelProvider;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.StringUtil;

public class ModelProviderGermling implements IGermlingModelProvider {

    private final String name;
    private final ILeafSpriteProvider leafSpriteProvider;

    @OnlyIn(Dist.CLIENT)
    private ModelResourceLocation germlingModel;

    @OnlyIn(Dist.CLIENT)
    private ModelResourceLocation pollenModel;

    public ModelProviderGermling(String uid, ILeafSpriteProvider leafSpriteProvider) {
        String modelName = uid.substring(
                (Constants.MOD_ID + ".tree").length()
        );

        modelName = StringUtil.camelCaseToUnderscores(modelName);

        // The legacy model assets use the "tree_" prefix. SilverLime is
        // the one legacy species whose model is named for its wood: "lime".
        if (modelName.equals("silver_lime")) {
            modelName = "lime";
        }

        this.name = "tree_" + modelName;
        this.leafSpriteProvider = leafSpriteProvider;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModels(Item item, IModelManager manager, EnumGermlingType type) {
        if (type == EnumGermlingType.SAPLING) {
            germlingModel = manager.getModelLocation("germlings/sapling." + name);
        } else if (type == EnumGermlingType.POLLEN) {
            pollenModel = manager.getModelLocation("pollen");
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public ModelResourceLocation getModel(EnumGermlingType type) {
        if (type == EnumGermlingType.POLLEN) {
            return pollenModel;
        }

        return germlingModel;
    }

    @Override
    public int getSpriteColor(EnumGermlingType type, int renderPass) {
        if (type == EnumGermlingType.POLLEN) {
            return leafSpriteProvider.getColor(false);
        }

        return 0xFFFFFF;
    }
}

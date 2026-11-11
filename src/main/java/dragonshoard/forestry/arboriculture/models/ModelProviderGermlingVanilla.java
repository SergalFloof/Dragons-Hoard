
package dragonshoard.forestry.arboriculture.models;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.arboriculture.EnumGermlingType;
import dragonshoard.forestry.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.forestry.api.arboriculture.IGermlingModelProvider;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.core.IModelManager;

@OnlyIn(Dist.CLIENT)
public class ModelProviderGermlingVanilla implements IGermlingModelProvider {

    private final EnumVanillaWoodType woodType;
    private final ILeafSpriteProvider leafSpriteProvider;

    private ModelResourceLocation germlingModel;
    private ModelResourceLocation pollenModel;

    public ModelProviderGermlingVanilla(
            EnumVanillaWoodType woodType,
            ILeafSpriteProvider leafSpriteProvider
    ) {
        this.woodType = woodType;
        this.leafSpriteProvider = leafSpriteProvider;
    }

    @Override
    public void registerModels(Item item, IModelManager manager, EnumGermlingType type) {
        if (type == EnumGermlingType.SAPLING) {
            String modelName = switch (woodType) {
                case OAK -> "oak_sapling";
                case SPRUCE -> "spruce_sapling";
                case BIRCH -> "birch_sapling";
                case JUNGLE -> "jungle_sapling";
                case ACACIA -> "acacia_sapling";
                case DARK_OAK -> "dark_oak_sapling";
            };

            germlingModel = manager.getModelLocation("minecraft", modelName);
        } else if (type == EnumGermlingType.POLLEN) {
            pollenModel = manager.getModelLocation("pollen");
        }
    }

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

package dragonshoard.arboretum.botany.genetics;


import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;

import java.util.Locale;

import dragonshoard.arboretum.api.botany.genetics.EnumFlowerStage;
import dragonshoard.arboretum.api.botany.genetics.IFlowerType;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.core.config.Constants;

public enum EnumFlowerType implements IFlowerType<EnumFlowerType>, StringRepresentable {

    DANDELION,
    POPPY,
    ORCHID,
    ALLIUM,
    BLUET,
    TULIP,
    DAISY,
    CORNFLOWER,
    PANSY,
    IRIS,
    LAVENDER(2),
    VIOLA,
    DAFFODIL,
    DAHLIA,
    PEONY(2),
    ROSE(2),
    LILAC(2),
    HYDRANGEA(2),
    FOXGLOVE(2),
    ZINNIA,
    CHRYSANTHEMUM,
    MARIGOLD,
    GERANIUM,
    AZALEA,
    PRIMROSE,
    ASTER,
    CARNATION,
    LILY,
    YARROW,
    Petunia,
    AGAPANTHUS,
    FUCHSIA,
    DIANTHUS,
    FORGET,
    ANEMONE,
    AQUILEGIA,
    EDELWEISS,
    SCABIOUS,
    CONEFLOWER,
    GAILLARDIA,
    AURICULA,
    CAMELLIA(2),
    GOLDENROD(2),
    ALTHEA(2),
    PENSTEMON(2),
    DELPHINIUM(2),
    HOLLYHOCK(2);

    public static final EnumFlowerType[] VALUES = values();
    public static int highestSection = 2;

    private final int sections;

    private ModelResourceLocation flower;
    private ModelResourceLocation seed;
    private ModelResourceLocation pollen;

    EnumFlowerType() {
        this(1);
    }

    EnumFlowerType(int sections) {
        this.sections = sections;
    }

    @Override
    public void registerModels(Item item, IModelManager manager, EnumFlowerStage type) {
        String modelPath;

        if (type == EnumFlowerStage.SEED) {
            modelPath = "item/flowers/seed";
        } else if (type == EnumFlowerStage.POLLEN) {
            modelPath = "item/flowers/pollen";
        } else {
            String prefix = sections > 1 ? "double/" : "";
            modelPath = "item/flowers/" + prefix + getName();
        }

        ModelResourceLocation model = new ModelResourceLocation(
                new ResourceLocation(Constants.ASSETS, modelPath),
                "inventory"
        );

        if (type == EnumFlowerStage.SEED) {
            seed = model;
        } else if (type == EnumFlowerStage.POLLEN) {
            pollen = model;
        } else {
            flower = model;
        }
    }

    @Override
    public ModelResourceLocation getModel(EnumFlowerStage type, boolean flowered) {
        if (type == EnumFlowerStage.SEED) {
            return seed;
        }

        if (type == EnumFlowerStage.POLLEN) {
            return pollen;
        }

        return flower;
    }

    @Override
    public int getSections() {
        return sections;
    }

    @Override
    public String getName() {
        return name().toLowerCase(Locale.ENGLISH);
    }

    @Override
    public String getSerializedName() {
        return getName();
    }
}

package dragonshoard.arboretum.api.botany.genetics;

import dragonshoard.arboretum.api.botany.gardening.EnumAcidity;
import dragonshoard.arboretum.api.botany.gardening.EnumMoisture;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.api.genetics.IAlleleProperty;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IAlleleFlowerSpecies extends IAlleleSpecies, IAlleleProperty<IAlleleFlowerSpecies> {

    IFlowerType getType();

    EnumAcidity getPH();

    EnumMoisture getMoisture();

    @OnlyIn(Dist.CLIENT)
    int getFlowerColor(EnumFlowerStage type, int renderPass);

    @OnlyIn(Dist.CLIENT)
    ModelResourceLocation getFlowerModel(EnumFlowerStage type, boolean flowered);

    @OnlyIn(Dist.CLIENT)
    void registerModels(Item item, IModelManager manager, EnumFlowerStage type);
}

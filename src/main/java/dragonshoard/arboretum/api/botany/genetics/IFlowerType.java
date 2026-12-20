package dragonshoard.arboretum.api.botany.genetics;

import dragonshoard.arboretum.api.core.IModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IFlowerType<I extends IFlowerType<I>> extends Comparable<I> {

    @OnlyIn(Dist.CLIENT)
    void registerModels(Item item, IModelManager manager, EnumFlowerStage type);

    @OnlyIn(Dist.CLIENT)
    ModelResourceLocation getModel(EnumFlowerStage type, boolean flowered);

    String getName();

    int getSections();

    int ordinal();
}
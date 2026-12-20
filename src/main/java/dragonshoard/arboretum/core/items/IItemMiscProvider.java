package dragonshoard.arboretum.core.items;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public interface IItemMiscProvider extends IItemEnum {

    @OnlyIn(Dist.CLIENT)
    void addInformation(List<String> tooltip);

    String getModelPath();
}
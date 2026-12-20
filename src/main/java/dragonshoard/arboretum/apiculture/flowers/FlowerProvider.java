package dragonshoard.arboretum.apiculture.flowers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import dragonshoard.arboretum.api.apiculture.FlowerManager;
import dragonshoard.arboretum.api.genetics.ICheckPollinatable;
import dragonshoard.arboretum.api.genetics.IFlowerProvider;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.core.util.Translator;

public class FlowerProvider implements IFlowerProvider {

    private static final String PLANT_TYPE_NETHER = "Nether";
    private static final String PLANT_TYPE_DESERT = "Desert";

    private final String flowerType;
    private final String unlocalizedDescription;

    public FlowerProvider(String flowerType, String unlocalizedDescription) {
        this.flowerType = flowerType;
        this.unlocalizedDescription = unlocalizedDescription;
    }

    @Override
    public String getFlowerType() {
        return flowerType;
    }

    @Override
    public boolean isAcceptedPollinatable(
            Level level,
            ICheckPollinatable pollinatable
    ) {
        String plantType = pollinatable.getPlantType();

        switch (flowerType) {
            case FlowerManager.FlowerTypeNether:
                return PLANT_TYPE_NETHER.equalsIgnoreCase(plantType);

            case FlowerManager.FlowerTypeCacti:
                return PLANT_TYPE_DESERT.equalsIgnoreCase(plantType);

            default:
                return !PLANT_TYPE_NETHER.equalsIgnoreCase(plantType);
        }
    }

    @Override
    public String getDescription() {
        return Translator.translateToLocal(unlocalizedDescription);
    }

    @Override
    public NonNullList<ItemStack> affectProducts(
            Level level,
            IIndividual individual,
            BlockPos pos,
            NonNullList<ItemStack> products
    ) {
        return products;
    }
}

package dragonshoard.arboretum.apiculture.genetics;

import java.util.EnumMap;
import java.util.Locale;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IBeeModelProvider;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.apiculture.items.ItemBeeGE;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DefaultBeeModelProvider implements IBeeModelProvider {

    public static final DefaultBeeModelProvider instance =
            new DefaultBeeModelProvider();

    private static final String BEE_ICON_DIRECTORY = "bees/default/";

    private final EnumMap<EnumBeeType, ModelResourceLocation> models =
            new EnumMap<>(EnumBeeType.class);

    private DefaultBeeModelProvider() {
    }

    @Override
    public void registerModels(Item item, IModelManager manager) {
        if (!(item instanceof ItemBeeGE beeItem)) {
            return;
        }

        EnumBeeType beeType = beeItem.getType();

        String modelName = BEE_ICON_DIRECTORY
                + beeType.name().toLowerCase(Locale.ENGLISH);

        models.put(
                beeType,
                manager.getModelLocation(modelName)
        );
    }

    @Nullable
    @Override
    public ModelResourceLocation getModel(EnumBeeType type) {
        return models.get(type);
    }
}


package dragonshoard.binnie.extrabees.client;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IBeeModelProvider;
import dragonshoard.forestry.api.core.IModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Locale;

@OnlyIn(Dist.CLIENT)
public class BeeModelProvider implements IBeeModelProvider {

    public static final BeeModelProvider instance = new BeeModelProvider();

    private static final ModelResourceLocation[] models =
            new ModelResourceLocation[EnumBeeType.values().length];

    private BeeModelProvider() {
    }

    @Override
    public void registerModels(
            final Item item,
            final IModelManager manager
    ) {
        String beeIconDirectory = "bees/default/";

        EnumBeeType beeType =
                BeeManager.beeRoot.getType(new ItemStack(item));

        if (beeType != null) {
            String beeTypeName =
                    beeIconDirectory
                            + beeType.toString().toLowerCase(Locale.ENGLISH);

            models[beeType.ordinal()] =
                    manager.getModelLocation("forestry", beeTypeName);

            manager.registerItemModel(
                    item,
                    0,
                    "forestry",
                    beeTypeName
            );
        }
    }

    @Override
    public ModelResourceLocation getModel(final EnumBeeType type) {
        return models[type.ordinal()];
    }
}

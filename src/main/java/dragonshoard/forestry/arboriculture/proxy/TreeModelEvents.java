package dragonshoard.forestry.arboriculture.proxy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import dragonshoard.DragonsHoard;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.models.baker.DoublePassBakedModel;

/**
 * Applies the migrated Extra Trees leaf and wood colors to the legacy
 * germling model families that remain in the Extra Trees asset namespace.
 */
@Mod.EventBusSubscriber(
        modid = DragonsHoard.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class TreeModelEvents {

    private TreeModelEvents() {
    }

    @SubscribeEvent
    public static void onBakeModels(ModelEvent.ModifyBakingResult event) {
        Map<String, TreeDefinition> treeDefinitions = new HashMap<>();

        for (TreeDefinition definition : TreeDefinition.values()) {
            if (definition.isExtraTree()) {
                treeDefinitions.put(
                        definition.getName().toLowerCase(Locale.ROOT),
                        definition
                );
            }
        }

        Map<ResourceLocation, BakedModel> models = event.getModels();

        for (ResourceLocation location : new ArrayList<>(models.keySet())) {
            if (!location.getNamespace().equals(Constants.EXTRA_TREES_MOD_ID)
                    || !location.getPath().startsWith("germlings")) {
                continue;
            }

            if (!(location instanceof ModelResourceLocation modelLocation)) {
                continue;
            }

            String variant = modelLocation.getVariant();
            int separator = variant.indexOf('=');

            if (separator >= 0) {
                variant = variant.substring(separator + 1);
            }

            TreeDefinition treeSpecies = treeDefinitions.get(
                    variant.toLowerCase(Locale.ROOT)
            );

            if (treeSpecies == null) {
                continue;
            }

            BakedModel bakedModel = models.get(location);

            if (bakedModel == null) {
                continue;
            }

            models.put(
                    location,
                    new DoublePassBakedModel(
                            bakedModel,
                            treeSpecies.getLeafColor().getRGB(),
                            treeSpecies.getWoodColor().getRGB()
                    )
            );
        }
    }
}

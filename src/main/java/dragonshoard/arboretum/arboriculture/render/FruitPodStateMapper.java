
package dragonshoard.arboretum.arboriculture.render;

import java.util.LinkedHashMap;
import java.util.Map;

import dragonshoard.arboretum.api.arboriculture.IAlleleFruit;
import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FruitPodStateMapper {

    public Map<BlockState, ModelResourceLocation> putStateModelLocations(
            Block block,
            IAlleleFruit fruit) {

        Map<BlockState, ModelResourceLocation> stateModelLocations =
                new LinkedHashMap<>();

        if (fruit == null || fruit.getModelName() == null) {
            return stateModelLocations;
        }

        String modId = fruit.getProvider().getModID();

        if (modId == null || modId.isEmpty()) {
            modId = Constants.MOD_ID;
        }

        ResourceLocation modelLocation = new ResourceLocation(
                modId,
                "pods/" + fruit.getModelName()
        );

        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            String propertyString = getPropertyString(state);

            stateModelLocations.put(
                    state,
                    new ModelResourceLocation(modelLocation, propertyString)
            );
        }

        return stateModelLocations;
    }

    private String getPropertyString(BlockState state) {
        StringBuilder properties = new StringBuilder();

        state.getValues().forEach((property, value) -> {
            if (properties.length() > 0) {
                properties.append(",");
            }

            appendProperty(properties, property, value);
        });

        return properties.length() == 0
                ? "normal"
                : properties.toString();
    }

    private <T extends Comparable<T>> void appendProperty(
            StringBuilder properties,
            net.minecraft.world.level.block.state.properties.Property<T> property,
            Comparable<?> value) {

        properties.append(property.getName())
                .append("=")
                .append(property.getName((T) value));
    }
}

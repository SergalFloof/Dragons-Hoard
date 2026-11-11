
package dragonshoard.forestry.core.render;

import com.google.common.collect.Maps;

import java.util.Map;
import java.util.Map.Entry;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class ForestryStateMapper {

    protected final Map<BlockState, ModelResourceLocation> mapStateModelLocations =
            Maps.newLinkedHashMap();

    @SuppressWarnings({"rawtypes", "unchecked"})
    public String getPropertyString(
            Map<Property<?>, Comparable<?>> properties
    ) {
        StringBuilder stringBuilder = new StringBuilder();

        for (Entry<Property<?>, Comparable<?>> entry : properties.entrySet()) {
            if (stringBuilder.length() != 0) {
                stringBuilder.append(",");
            }

            Property property = entry.getKey();
            Comparable value = entry.getValue();

            stringBuilder.append(property.getName());
            stringBuilder.append("=");
            stringBuilder.append(property.getName(value));
        }

        if (stringBuilder.length() == 0) {
            stringBuilder.append("normal");
        }

        return stringBuilder.toString();
    }
}

package dragonshoard.forestry.botany.models;


import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.botany.genetics.IFlowerType;
import dragonshoard.forestry.botany.blocks.BlockFlower;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.LinkedHashMap;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class StateMapperFlower {

    public ModelResourceLocation getModelResourceLocation(BlockState state) {
        Map<Property<?>, Comparable<?>> properties =
                new LinkedHashMap<>(state.getValues());

        IFlowerType flowerType = (IFlowerType) state.getValue(BlockFlower.FLOWER);

        if (flowerType.getSections() < 2) {
            properties.remove(BlockFlower.SECTION);
        } else if (flowerType.getSections() <= state.getValue(BlockFlower.SECTION)) {
            properties.put(
                    BlockFlower.SECTION,
                    flowerType.getSections() - 1
            );
        }

        if (state.getValue(BlockFlower.SEED)) {
            properties.remove(BlockFlower.SECTION);
            properties.remove(BlockFlower.FLOWER);
            properties.remove(BlockFlower.FLOWERED);
        } else {
            properties.remove(BlockFlower.SEED);
        }

        StringBuilder variant = new StringBuilder();

        for (Map.Entry<Property<?>, Comparable<?>> entry : properties.entrySet()) {
            if (!variant.isEmpty()) {
                variant.append(',');
            }

            variant.append(entry.getKey().getName())
                    .append('=')
                    .append(getPropertyName(entry.getKey(), entry.getValue()));
        }

        return new ModelResourceLocation(
                new ResourceLocation(Constants.BOTANY_MOD_ID, "flower"),
                variant.toString()
        );
    }

    private static <T extends Comparable<T>> String getPropertyName(
            Property<T> property,
            Comparable<?> value
    ) {
        return property.getName((T) value);
    }
}
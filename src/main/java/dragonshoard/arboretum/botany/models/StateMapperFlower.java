package dragonshoard.arboretum.botany.models;


import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.LinkedHashMap;
import java.util.Map;

import dragonshoard.arboretum.api.botany.genetics.IFlowerType;
import dragonshoard.arboretum.botany.blocks.BlockFlower;
import dragonshoard.arboretum.core.config.Constants;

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
        		new ResourceLocation(Constants.ASSETS, "flower"),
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
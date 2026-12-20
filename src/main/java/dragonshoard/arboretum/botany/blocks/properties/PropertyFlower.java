
package dragonshoard.arboretum.botany.blocks.properties;

import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Optional;

import dragonshoard.arboretum.api.botany.genetics.IFlowerType;

public class PropertyFlower<I extends IFlowerType<I>> extends Property<I> {

    private final List<I> possibleValues;

    public PropertyFlower(String name, Class<I> flowerTypeClass) {
        super(name, flowerTypeClass);

        I[] values = flowerTypeClass.getEnumConstants();

        if (values == null) {
            throw new IllegalArgumentException(
                    "Flower type class must be an enum: " + flowerTypeClass.getName()
            );
        }

        this.possibleValues = List.of(values);
    }

    @Override
    public List<I> getPossibleValues() {
        return this.possibleValues;
    }

    @Override
    public String getName(I value) {
        return value.getName().toLowerCase(java.util.Locale.ENGLISH);
    }

    @Override
    public Optional<I> getValue(String value) {
        return this.possibleValues.stream()
                .filter(type -> type.getName().equalsIgnoreCase(value))
                .findFirst();
    }
}

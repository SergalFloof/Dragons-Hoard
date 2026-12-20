
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import dragonshoard.arboretum.api.arboriculture.IWoodType;
import net.minecraft.world.level.block.state.properties.Property;

public abstract class PropertyWoodType<T extends Enum<T> & IWoodType> extends Property<T> {

    private final Collection<T> allowedValues;

    protected PropertyWoodType(
        String name,
        Class<T> valueClass,
        Collection<T> allowedValues
    ) {
        super(name, valueClass);
        this.allowedValues = Collections.unmodifiableCollection(allowedValues);
    }

    @Override
    public Collection<T> getPossibleValues() {
        return allowedValues;
    }

    @Override
    public String getName(T value) {
        return value.getSerializedName();
    }

    @Override
    public Optional<T> getValue(String name) {
        for (T value : allowedValues) {
            if (value.getSerializedName().equals(name)) {
                return Optional.of(value);
            }
        }

        return Optional.empty();
    }

    public Collection<T> getAllowedValues() {
        return allowedValues;
    }

    public T getFirstType() {
        return allowedValues.iterator().next();
    }
}

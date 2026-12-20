
package dragonshoard.arboretum.core.blocks.properties;

import java.util.List;
import java.util.Optional;

import com.google.common.base.MoreObjects;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleProperty;
import net.minecraft.world.level.block.state.properties.Property;

public abstract class PropertyAllele<A extends IAlleleProperty<A>> extends Property<A> {

    protected PropertyAllele(String name, Class<A> valueClass) {
        super(name, valueClass);
    }

    @Override
    public String getName() {
        return super.getName();
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
        		.add("name", getName())
                .add("clazz", getValueClass())
                .add("values", getPossibleValues())
                .toString();
    }


    @Override
    public Optional<A> getValue(String value) {
        IAllele allele = AlleleManager.alleleRegistry.getAllele(value);
        Class<A> valueClass = getValueClass();

        if (allele != null && valueClass.isInstance(allele)) {
            return Optional.of(valueClass.cast(allele));
        }

        return Optional.empty();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || getClass() != object.getClass()) {
            return false;
        }

        PropertyAllele<?> other = (PropertyAllele<?>) object;
        return getName().equals(other.getName());
    }

    @Override
    public abstract List<A> getPossibleValues();
}

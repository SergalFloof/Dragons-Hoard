
package dragonshoard.binnie.extratrees.blocks.property;

import dragonshoard.binnie.extratrees.genetics.ETTreeDefinition;

import net.minecraft.world.level.block.state.properties.Property;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class PropertyETTypeFruit extends Property<PropertyETTypeFruit.LeafVariant> {

    private static final List<LeafVariant> DEFINITIONS = createDefinitions();

    private final Collection<LeafVariant> allowedValues;
    private final Map<String, LeafVariant> nameToValue = new HashMap<>();

    private static List<LeafVariant> createDefinitions() {
        List<LeafVariant> definitions = new java.util.ArrayList<>();
        int metadata = 0;

        for (ETTreeDefinition definition : ETTreeDefinition.VALUES) {
            if (definition.hasFruitLeaves()) {
                definitions.add(new LeafVariant(definition, metadata++));
            }
        }

        return List.copyOf(definitions);
    }

    public static List<LeafVariant> getDefinitions() {
        return DEFINITIONS;
    }

    public static LeafVariant getVariant(int metadata) {
        if (metadata < 0 || metadata >= DEFINITIONS.size()) {
            throw new IllegalArgumentException(
                    "Invalid fruit leaf metadata: " + metadata
            );
        }

        return DEFINITIONS.get(metadata);
    }

    public static int getBlockCount(int variantsPerBlock) {
        if (variantsPerBlock <= 0) {
            throw new IllegalArgumentException(
                    "variantsPerBlock must be greater than zero"
            );
        }

        return (int) Math.ceil(
                (double) DEFINITIONS.size() / variantsPerBlock
        );
    }

    public static PropertyETTypeFruit create(
            String name,
            int blockNumber,
            int variantsPerBlock
    ) {
        if (blockNumber < 0) {
            throw new IllegalArgumentException(
                    "blockNumber cannot be negative"
            );
        }

        if (variantsPerBlock <= 0) {
            throw new IllegalArgumentException(
                    "variantsPerBlock must be greater than zero"
            );
        }

        int minMetadata = blockNumber * variantsPerBlock;
        int maxMetadata = minMetadata + variantsPerBlock - 1;

        List<LeafVariant> allowedValues = DEFINITIONS.stream()
                .filter(variant -> variant.metadata >= minMetadata
                        && variant.metadata <= maxMetadata)
                .toList();

        return new PropertyETTypeFruit(name, allowedValues);
    }

    protected PropertyETTypeFruit(
            String name,
            Collection<LeafVariant> allowedValues
    ) {
        super(name, LeafVariant.class);

        if (allowedValues.isEmpty()) {
            throw new IllegalArgumentException(
                    "A fruit leaf property must have at least one allowed value"
            );
        }

        this.allowedValues = List.copyOf(allowedValues);

        for (LeafVariant variant : this.allowedValues) {
            String serializedName = variant.definition.getName();

            if (nameToValue.putIfAbsent(serializedName, variant) != null) {
                throw new IllegalArgumentException(
                        "Multiple values have the same name '"
                                + serializedName + "'"
                );
            }
        }
    }

    @Override
    public Collection<LeafVariant> getPossibleValues() {
        return allowedValues;
    }

    @Override
    public Optional<LeafVariant> getValue(String value) {
        return Optional.ofNullable(nameToValue.get(value));
    }

    @Override
    public String getName(LeafVariant value) {
        return value.definition.getName();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof PropertyETTypeFruit property)
                || !super.equals(object)) {
            return false;
        }

        return allowedValues.equals(property.allowedValues)
                && nameToValue.equals(property.nameToValue);
    }

   

    public LeafVariant getFirstType() {
        return allowedValues.iterator().next();
    }

    public static class LeafVariant implements Comparable<LeafVariant> {

        public final ETTreeDefinition definition;
        public final int metadata;

        public LeafVariant(ETTreeDefinition definition, int metadata) {
            this.definition = Objects.requireNonNull(definition);
            this.metadata = metadata;
        }

        @Override
        public int compareTo(LeafVariant other) {
            return Integer.compare(metadata, other.metadata);
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof LeafVariant other)) {
                return false;
            }

            return metadata == other.metadata
                    && definition == other.definition;
        }

        @Override
        public int hashCode() {
            return Objects.hash(definition, metadata);
        }
    }
}

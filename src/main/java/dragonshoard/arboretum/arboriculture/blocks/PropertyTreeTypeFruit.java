
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import net.minecraft.world.level.block.state.properties.Property;

public class PropertyTreeTypeFruit extends Property<PropertyTreeTypeFruit.LeafVariant> {

    private static List<LeafVariant> definitions;

    public static List<LeafVariant> getDefinitions() {
        if (definitions == null) {
            definitions = new ArrayList<>();

            int metadata = 0;

            for (TreeDefinition definition : TreeDefinition.VALUES) {
                if (definition.hasFruitLeaves()) {
                    definitions.add(new LeafVariant(definition, metadata++));
                }
            }
        }

        return definitions;
    }

    public static LeafVariant getVariant(int metadata) {
        return getDefinitions().get(metadata);
    }

    public static int getBlockCount(int variantsPerBlock) {
        return (int) Math.ceil(
                (float) getDefinitions().size() / variantsPerBlock
        );
    }

    public static PropertyTreeTypeFruit create(
            String name,
            int blockNumber,
            int variantsPerBlock) {

        int blockCount = getBlockCount(variantsPerBlock);
        int totalVariants = getDefinitions().size();

        int minMeta = blockNumber * variantsPerBlock;
        int maxMeta = minMeta + variantsPerBlock - 1;

        // Avoid creating a final block with only one variant.
        if (totalVariants % variantsPerBlock == 1) {
            if (blockNumber == blockCount - 2) {
                maxMeta--;
            } else if (blockNumber == blockCount - 1) {
                minMeta--;
            }
        }

        List<LeafVariant> allowedValues = new ArrayList<>();

        for (LeafVariant variant : getDefinitions()) {
            if (variant.metadata >= minMeta
                    && variant.metadata <= maxMeta) {
                allowedValues.add(variant);
            }
        }

        return new PropertyTreeTypeFruit(name, allowedValues);
    }

    private final Collection<LeafVariant> allowedValues;
    private final Map<String, LeafVariant> nameToValue = new HashMap<>();

    protected PropertyTreeTypeFruit(
            String name,
            Collection<LeafVariant> allowedValues) {

        super(name, LeafVariant.class);

        this.allowedValues = List.copyOf(allowedValues);

        for (LeafVariant variant : this.allowedValues) {
            String valueName = variant.definition.getName();

            if (nameToValue.containsKey(valueName)) {
                throw new IllegalArgumentException(
                        "Multiple values have the same name '" + valueName + "'"
                );
            }

            nameToValue.put(valueName, variant);
        }
    }

    public Collection<LeafVariant> getAllowedValues() {
        return allowedValues;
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

    public LeafVariant getFirstType() {
        return allowedValues.iterator().next();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof PropertyTreeTypeFruit property)
                || !super.equals(object)) {
            return false;
        }

        return allowedValues.equals(property.allowedValues)
                && nameToValue.equals(property.nameToValue);
    }


    public static class LeafVariant implements Comparable<LeafVariant> {

        public final TreeDefinition definition;
        public final int metadata;

        public LeafVariant(TreeDefinition definition, int metadata) {
            this.definition = definition;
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

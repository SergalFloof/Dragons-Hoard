
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.Arrays;
import java.util.Collection;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;

public class PropertyForestryWoodType
        extends PropertyWoodType<EnumForestryWoodType> {

    public static PropertyForestryWoodType[] create(
            String name,
            int variantsPerBlock
    ) {
        int variantCount = (int) Math.ceil(
                (double) EnumForestryWoodType.VALUES.length
                        / variantsPerBlock
        );

        PropertyForestryWoodType[] variants =
                new PropertyForestryWoodType[variantCount];

        /*
         * Normally, variants are grouped using the requested maximum
         * number per block.
         *
         * If that would leave exactly one variant in the final block,
         * distribute the variants evenly instead. Minecraft block-state
         * properties cannot have only one possible value.
         */
        boolean balanceGroups =
                EnumForestryWoodType.VALUES.length % variantsPerBlock == 1;

        int baseGroupSize = balanceGroups
                ? EnumForestryWoodType.VALUES.length / variantCount
                : variantsPerBlock;

        int extraVariants = balanceGroups
                ? EnumForestryWoodType.VALUES.length % variantCount
                : 0;

        int minMetadata = 0;

        for (int variantNumber = 0;
             variantNumber < variantCount;
             variantNumber++) {

            int groupSize = baseGroupSize
                    + (variantNumber < extraVariants ? 1 : 0);

            int maxMetadata = minMetadata + groupSize - 1;

            final int groupMinMetadata = minMetadata;
            final int groupMaxMetadata = maxMetadata;

            Collection<EnumForestryWoodType> allowedValues =
                    Arrays.stream(EnumForestryWoodType.VALUES)
                            .filter(woodType ->
                                    woodType.getMetadata() >= groupMinMetadata
                                    && woodType.getMetadata() <= groupMaxMetadata
                            )
                            .toList();

            variants[variantNumber] = new PropertyForestryWoodType(
                    name,
                    EnumForestryWoodType.class,
                    allowedValues
            );

            minMetadata = maxMetadata + 1;
        }

        return variants;
    }

    protected PropertyForestryWoodType(
            String name,
            Class<EnumForestryWoodType> valueClass,
            Collection<EnumForestryWoodType> allowedValues
    ) {
        super(name, valueClass, allowedValues);
    }
}

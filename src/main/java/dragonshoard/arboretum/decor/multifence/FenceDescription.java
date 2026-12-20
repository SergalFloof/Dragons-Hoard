
package dragonshoard.arboretum.decor.multifence;

import javax.annotation.Nullable;

import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;

public class FenceDescription {

    private final FenceType fenceType;
    private final CarpentryWoodMaterial primaryMaterial;
    private final CarpentryWoodMaterial secondaryMaterial;

    public FenceDescription(
            final FenceType fenceType,
            final CarpentryWoodMaterial primaryMaterial,
            final CarpentryWoodMaterial secondaryMaterial
    ) {
        this.fenceType = fenceType;
        this.primaryMaterial = primaryMaterial;
        this.secondaryMaterial = secondaryMaterial;
    }

    @Nullable
    public static FenceDescription fromMetadata(final int metadata) {
        final int primaryIndex = metadata & 0xFF;
        final int typeMetadata = metadata >> 8 & 0xFF;
        final int secondaryIndex = metadata >> 16 & 0xFF;

        final CarpentryWoodMaterial primary =
                CarpentryWoodMaterial.getByIndex(primaryIndex);

        final CarpentryWoodMaterial secondary =
                CarpentryWoodMaterial.getByIndex(secondaryIndex);

        final FenceType type = new FenceType(typeMetadata);

        if (primary == null || secondary == null || !type.isValid()) {
            return null;
        }

        return new FenceDescription(type, primary, secondary);
    }

    public int getMetadata() {
        return this.primaryMaterial.getIndex()
                | (this.fenceType.ordinal() << 8)
                | (this.secondaryMaterial.getIndex() << 16);
    }

    public FenceType getFenceType() {
        return this.fenceType;
    }

    public CarpentryWoodMaterial getPrimaryMaterial() {
        return this.primaryMaterial;
    }

    public CarpentryWoodMaterial getSecondaryMaterial() {
        return this.secondaryMaterial;
    }
}

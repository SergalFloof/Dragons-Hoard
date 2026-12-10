
package dragonshoard.forestry.decor.multifence;

import dragonshoard.forestry.core.utils.Translator;

public class FenceType {

    private final int size;
    private final boolean solid;
    private final boolean embossed;

    public FenceType(
            final int size,
            final boolean solid,
            final boolean embossed
    ) {
        this.size = size;
        this.solid = solid;
        this.embossed = embossed;
    }

    public FenceType(final int metadata) {
        this.size = metadata & 0x3;
        this.solid = (metadata >> 2 & 0x1) > 0;
        this.embossed = (metadata >> 3 & 0x1) > 0;
    }

    public int ordinal() {
        return this.size
                + (this.solid ? 1 : 0) * 4
                + (this.embossed ? 1 : 0) * 8;
    }

    public boolean isValid() {
        return this.size >= 0 && this.size <= 2;
    }

    public boolean isPlain() {
        return this.size == 0 && !this.solid && !this.embossed;
    }

    public int getSize() {
        return this.size;
    }

    public boolean isSolid() {
        return this.solid;
    }

    public boolean isEmbossed() {
        return this.embossed;
    }

    public String getPrefix() {
        String prefix = "";

        if (this.size == 1) {
            prefix += Translator.translateToLocal(
                    "dragonshoard.forestry.multifence.full.type"
            );
        } else if (this.size == 2) {
            prefix += Translator.translateToLocal(
                    "dragonshoard.forestry.multifence.low.type"
            );
        }

        if (this.solid) {
            if (!prefix.isEmpty()) {
                prefix += " ";
            }
            prefix += Translator.translateToLocal(
                    "dragonshoard.forestry.multifence.solid.type"
            );
        }

        if (this.embossed) {
            if (!prefix.isEmpty()) {
                prefix += " ";
            }
            prefix += Translator.translateToLocal(
                    "dragonshoard.forestry.multifence.embedded.type"
            );
        }

        return prefix.isEmpty() ? "" : prefix + " ";
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof FenceType other)) {
            return false;
        }

        return this.size == other.size
                && this.solid == other.solid
                && this.embossed == other.embossed;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(
                this.size,
                this.solid,
                this.embossed
        );
    }
}

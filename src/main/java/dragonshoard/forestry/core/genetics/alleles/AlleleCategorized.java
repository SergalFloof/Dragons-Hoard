package dragonshoard.forestry.core.genetics.alleles;

import org.apache.commons.lang3.text.WordUtils;

import dragonshoard.forestry.core.utils.Translator;

/**
 * Alleles that have a category with several values inherit from this class.
 * For example, temperature tolerances or speeds are categories with several values.
 * <p>
 * This class helps localization by allowing specific names like
 * dragonshoard.forestry.allele.speed.fast
 * and can fall back on generic names like
 * dragonshoard.forestry.allele.fast
 */
public abstract class AlleleCategorized extends Allele {
    private final String modId;
    private final String category;
    private final String valueName;

    protected AlleleCategorized(String modId, String category, String valueName, boolean isDominant) {
        super(
                modId,
                getUid(modId, category, valueName),
                modId + ".allele." + category + '.' + valueName,
                isDominant
        );
        this.modId = modId;
        this.category = category;
        this.valueName = valueName;
    }

    private static String getUid(String modId, String category, String valueName) {
        return modId + '.' + category + WordUtils.capitalize(valueName);
    }

    @Override
    public String getUnlocalizedName() {
        String customName = modId + ".allele." + category + '.' + valueName;
        if (Translator.canTranslateToLocal(customName)) {
            return customName;
        }
        return modId + ".allele." + valueName;
    }
}

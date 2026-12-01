package dragonshoard.forestry.core.circuits;

import dragonshoard.forestry.core.utils.Translator;

public enum EnumBeeBooleanModifier {
    SEALED,
    SELF_LIGHTED,
    SUNLIGHT_STIMULATED,
    HELLISH;

    public String getName() {
        return Translator.translateToLocal(
                "for.beebooleanmodifier." + name().toLowerCase()
        );
    }
}
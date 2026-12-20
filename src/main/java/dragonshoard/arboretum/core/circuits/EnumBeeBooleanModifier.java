package dragonshoard.arboretum.core.circuits;

import dragonshoard.core.util.Translator;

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
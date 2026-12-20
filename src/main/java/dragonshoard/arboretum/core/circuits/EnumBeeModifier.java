package dragonshoard.arboretum.core.circuits;

import dragonshoard.core.util.Translator;

public enum EnumBeeModifier {
    TERRITORY,
    MUTATION,
    LIFESPAN,
    PRODUCTION,
    FLOWERING,
    GENETIC_DECAY;

    public String getName() {
        return Translator.translateToLocal(
                "for.beemodifier." + name().toLowerCase()
        );
    }
}
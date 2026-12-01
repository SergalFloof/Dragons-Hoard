package dragonshoard.forestry.core.circuits;

import dragonshoard.forestry.core.utils.Translator;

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
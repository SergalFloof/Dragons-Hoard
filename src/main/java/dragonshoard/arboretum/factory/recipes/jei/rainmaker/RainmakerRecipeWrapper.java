package dragonshoard.arboretum.factory.recipes.jei.rainmaker;

import dragonshoard.arboretum.api.fuels.RainSubstrate;

public class RainmakerRecipeWrapper {

    private final RainSubstrate substrate;

    public RainmakerRecipeWrapper(RainSubstrate substrate) {
        this.substrate = substrate;
    }

    public RainSubstrate getSubstrate() {
        return substrate;
    }
}

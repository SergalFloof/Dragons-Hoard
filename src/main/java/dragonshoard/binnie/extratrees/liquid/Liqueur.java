
package dragonshoard.binnie.extratrees.liquid;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.EnumContainerType;
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.alcohol.CocktailLiquid;
import dragonshoard.binnie.extratrees.alcohol.ICocktailIngredient;
import dragonshoard.binnie.extratrees.alcohol.ICocktailIngredientProvider;
import dragonshoard.forestry.core.fluids.FluidType;
import dragonshoard.forestry.core.fluids.IFluidDefinition;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

public enum Liqueur implements IFluidDefinition, ICocktailIngredientProvider {

    Almond("liqueur.almond", 14966063, 0.3, 0.2F),
    Orange("liqueur.orange", 16353536, 0.4, 0.2F),
    Banana("liqueur.banana", 16302592, 0.5, 0.2F),
    Chocolate("liqueur.chocolate", 12667680, 0.3, 0.2F),
    Mint("liqueur.mint", 2737788, 0.4, 0.2F),
    Hazelnut("liqueur.hazelnut", 15570987, 0.3, 0.2F),
    Cinnamon("liqueur.cinnamon", 15028224, 0.3, 0.2F),
    Coffee("liqueur.coffee", 9847577, 0.4, 0.2F),
    Melon("liqueur.melon", 11584049, 0.4, 0.2F),
    Anise("liqueur.anise", 14344681, 0.3, 0.2F),
    Peach("liqueur.peach", 16684384, 0.4, 0.2F),
    Lemon("liqueur.lemon", 16311405, 0.4, 0.2F),
    Herbal("liqueur.herbal", 16700673, 0.3, 0.2F),
    Cherry("liqueur.cherry", 14096641, 0.5, 0.2F),
    Blackcurrant("liqueur.blackcurrant", 6962541, 0.5, 0.2F),
    Blackberry("liqueur.blackberry", 6837581, 0.5, 0.2F),
    Raspberry("liqueur.raspberry", 10158848, 0.5, 0.2F);

    static {
        Liqueur.Almond.addFlavour("cropAlmond");
        Liqueur.Orange.addFlavour("cropOrange");
        Liqueur.Banana.addFlavour("cropBanana");
        Liqueur.Chocolate.addFlavour("cropCocoa");
        Liqueur.Mint.addFlavour("cropMint");
        Liqueur.Hazelnut.addFlavour("cropHazelnut");
        Liqueur.Cinnamon.addFlavour("cropCinnamon");
        Liqueur.Coffee.addFlavour("cropCoffee");
        Liqueur.Melon.addFlavour("cropMelon");
        Liqueur.Anise.addFlavour("cropAnise");
        Liqueur.Peach.addFlavour("cropPeach");
        Liqueur.Lemon.addFlavour("cropLemon");
        Liqueur.Herbal.addFlavour("cropHerbal");
        Liqueur.Cherry.addFlavour("cropCherry");
        Liqueur.Blackcurrant.addFlavour("cropBlackcurrant");
        Liqueur.Blackberry.addFlavour("cropBlackberry");
        Liqueur.Raspberry.addFlavour("cropRaspberry");
    }

    private final float abv;
    private final FluidType type;
    private final CocktailLiquid cocktailLiquid;

    Liqueur(
            final String ident,
            final int color,
            final double transparency,
            final float abv
    ) {
        this.abv = abv;

        final ResourceLocation texture = new ResourceLocation(
                Constants.EXTRA_TREES_MOD_ID,
                "blocks/liquids/liquid"
        );

        this.type = new FluidType(
                ident,
                String.format(
                        "%s.fluid.%s.%s",
                        ExtraTrees.instance.getModId(),
                        "Liqueur",
                        this.name()
                ),
                color
        )
                .setTransparency(transparency)
                .setTextures(texture, texture)
                .setShowHandler(container ->
                        container == EnumContainerType.GLASS
                );

        this.cocktailLiquid = new CocktailLiquid(this.type, this.abv);
    }

    private void addFlavour(final String oreDict) {
        // TODO implement flavour registration.
    }

    @Override
    public String toString() {
        return this.type.toString();
    }

    @Override
    public FluidStack get(final int amount) {
        return this.type.get(amount);
    }

    @Override
    public FluidType getType() {
        return this.type;
    }

    @Override
    public ICocktailIngredient getIngredient() {
        return this.cocktailLiquid;
    }
}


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

public enum Juice implements IFluidDefinition, ICocktailIngredientProvider {

    Apple("juice.apple", 16763442, 0.7, "Apple", "Apple"),
    Apricot("juice.apricot", 16758046, 0.6, "Apricot", "Apricot"),
    Banana("juice.banana", 15324291, 0.6, "Banana", "Banana"),
    Cherry("juice.cherry", 13044511, 0.6, "Cherry", "Cherry"),
    Elderberry("juice.elderberry", 4204073, 0.6, "Elderberry", "Elderberry"),
    Lemon("juice.lemon", 14604882, 0.7, "Lemon", "Lemon"),
    Lime("juice.lime", 12177007, 0.6, "Lime", "Lime"),
    Orange("juice.orange", 16359983, 0.8, "Orange", "Orange"),
    Peach("juice.peach", 16434525, 0.7, "Peach", "Peach"),
    Plum("juice.plum", 10559249, 0.7, "Plum", "Plum"),
    Carrot("juice.carrot", 16485911, 0.7, "Carrot", "Carrot"),
    Tomato("juice.tomato", 12731438, 0.7, "Tomato", "Tomato"),
    Cranberry("juice.cranberry", 12920629, 0.7, "Cranberry", "Cranberry"),
    Grapefruit("juice.grapefruit", 15897173, 0.6, "Grapefruit", "Grapefruit"),
    Olive("juice.olive", 16042240, 0.6, "Olive", "Olive"),
    Pineapple("juice.pineapple", 15189319, 0.6, "Pineapple", "Pineapple"),
    Pear("juice.pear", 14204773, 0.6, "Pear", "Pear"),
    WhiteGrape("juice.white.grape", 16507769, 0.6, "WhiteGrape", "Grape"),
    RedGrape("juice.red.grape", 9775412, 0.6, "RedGrape", "Grape"),
	
	Kumquat("juice.kumquat", 15182570, 0.7, "Kumquat", "Kumquat"),
	Blackthorn("juice.blackthorn", 4204073, 0.6, "Blackthorn", "Blackthorn"),
	CherryPlum("juice.cherry.plum", 13044511, 0.6, "CherryPlum", "CherryPlum"),
	BuddhaHand("juice.buddha.hand", 14604882, 0.7, "BuddhaHand", "BuddhaHand"),
	Citron("juice.citron", 14604882, 0.7, "Citron", "Citron"),
	Pomelo("juice.pomelo", 16359983, 0.7, "Pomelo", "Pomelo"),
	OsangeOrange("juice.osange.orange", 16359983, 0.7, "OsangeOrange", "OsangeOrange"),
	Cashew("juice.cashew", 14204773, 0.6, "Cashew", "Cashew"),
	Avocado("juice.avocado", 10559249, 0.6, "Avocado", "Avocado"),
	Chilli("juice.chilli", 12731438, 0.7, "Chilli", "Chilli"),
	Mango("juice.mango", 16359983, 0.7, "Mango", "Mango"),
	Starfruit("juice.starfruit", 15189319, 0.6, "Starfruit", "Starfruit"),
	Candlenut("juice.candlenut", 14204773, 0.6, "Candlenut", "Candlenut"),
	Papaya("juice.papaya", 16359983, 0.7, "Papaya", "Papaya"),
	Date("juice.date", 14204773, 0.6, "Date", "Date");

    private final String squeezing;
    private final String oreDict;
    private final FluidType type;
    private final CocktailLiquid cocktailLiquid;

    Juice(
            final String ident,
            final int colour,
            final double transparency,
            final String squeezing,
            final String oreDict
    ) {
        this.squeezing = "crop" + squeezing;
        this.oreDict = "food" + oreDict + "juice";

        final ResourceLocation texture = new ResourceLocation(
                Constants.EXTRA_TREES_MOD_ID,
                "blocks/liquids/liquid"
        );

        this.type = new FluidType(
                ident,
                String.format(
                        "%s.fluid.%s.%s",
                        ExtraTrees.instance.getModId(),
                        "Juice",
                        this.name()
                ),
                colour
        )
                .setTransparency(transparency)
                .setTextures(texture, texture)
                .setShowHandler(container ->
                        container == EnumContainerType.GLASS
                );

        this.cocktailLiquid = new CocktailLiquid(this.type, 0.0F);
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
    public ICocktailIngredient getIngredient() {
        return this.cocktailLiquid;
    }

    @Override
    public FluidType getType() {
        return this.type;
    }

    public String getSqueezing() {
        return this.squeezing;
    }

    public String getOreDict() {
        return this.oreDict;
    }
}


package dragonshoard.forestry.arboriculture.genetics.alleles;

import javax.annotation.Nullable;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import dragonshoard.forestry.arboriculture.FruitProviderNone;
import dragonshoard.forestry.arboriculture.FruitProviderPod;
import dragonshoard.forestry.arboriculture.FruitProviderPod.EnumPodType;
import dragonshoard.forestry.arboriculture.FruitProviderRipening;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.ItemFruit.EnumFruit;
import static dragonshoard.forestry.api.arboriculture.EnumFruitFamily.JUNGLE;
import static dragonshoard.forestry.api.arboriculture.EnumFruitFamily.NONE;
import static dragonshoard.forestry.api.arboriculture.EnumFruitFamily.NUX;
import static dragonshoard.forestry.api.arboriculture.EnumFruitFamily.POMES;
import static dragonshoard.forestry.api.arboriculture.EnumFruitFamily.PRUNES;
import static dragonshoard.forestry.api.arboriculture.EnumFruitFamily.BERRY;
import static dragonshoard.forestry.api.arboriculture.EnumFruitFamily.CITRUS;

public class AlleleFruits {

	public static final IAlleleFruit fruitNone;
	public static final IAlleleFruit fruitApple;
	public static final IAlleleFruit fruitCocoa;
	public static final IAlleleFruit fruitChestnut;
	public static final IAlleleFruit fruitWalnut;
	public static final IAlleleFruit fruitCherry;
	public static final IAlleleFruit fruitDates;
	public static final IAlleleFruit fruitPapaya;
	public static final IAlleleFruit fruitLemon;
	public static final IAlleleFruit fruitPlum;
	public static final IAlleleFruit fruitBlackthorn;
	public static final IAlleleFruit fruitCherryPlum;
	public static final IAlleleFruit fruitPeach;
	public static final IAlleleFruit fruitNectarine;
	public static final IAlleleFruit fruitApricot;
	public static final IAlleleFruit fruitAlmond;
	public static final IAlleleFruit fruitWildCherry;
	public static final IAlleleFruit fruitSourCherry;
	public static final IAlleleFruit fruitBlackCherry;
	public static final IAlleleFruit fruitFig;
	public static final IAlleleFruit fruitElderberry;
	public static final IAlleleFruit fruitOlive;
	public static final IAlleleFruit fruitOrange;
	public static final IAlleleFruit fruitManderin;
	public static final IAlleleFruit fruitTangerine;
	public static final IAlleleFruit fruitSatsuma;
	public static final IAlleleFruit fruitKeyLime;
	public static final IAlleleFruit fruitLime;
	public static final IAlleleFruit fruitFingerLime;
	public static final IAlleleFruit fruitPomelo;
	public static final IAlleleFruit fruitGrapefruit;
	public static final IAlleleFruit fruitKumquat;
	public static final IAlleleFruit fruitCitron;
	public static final IAlleleFruit fruitBuddhaHand;
	public static final IAlleleFruit fruitCrabapple;
	public static final IAlleleFruit fruitMango;
	public static final IAlleleFruit fruitPear;
	public static final IAlleleFruit fruitOsageOrange;
	public static final IAlleleFruit fruitBanana;
	public static final IAlleleFruit fruitRedBanana;
	public static final IAlleleFruit fruitPlantain;
	public static final IAlleleFruit fruitCoffee;
	public static final IAlleleFruit fruitCoconut;
	public static final IAlleleFruit fruitCashew;
	public static final IAlleleFruit fruitAvocado;
	public static final IAlleleFruit fruitNutmeg;
	public static final IAlleleFruit fruitAllspice;
	public static final IAlleleFruit fruitChilli;
	public static final IAlleleFruit fruitStarAnise;
	public static final IAlleleFruit fruitStarfruit;
	public static final IAlleleFruit fruitCandlenut;
	public static final IAlleleFruit fruitHazelnut;
	public static final IAlleleFruit fruitButternut;
	public static final IAlleleFruit fruitBeechnut;
	public static final IAlleleFruit fruitPecan;
	public static final IAlleleFruit fruitBrazilNut;
	public static final IAlleleFruit fruitAcorn;
	public static final IAlleleFruit fruitGingkoNut;

	public static final IAlleleFruit fruitClove;

	public static final IAlleleFruit fruitBlackcurrant;
	public static final IAlleleFruit fruitRedcurrant;
	public static final IAlleleFruit fruitBlackberry;
	public static final IAlleleFruit fruitRaspberry;
	public static final IAlleleFruit fruitBlueberry;
	public static final IAlleleFruit fruitCranberry;
	public static final IAlleleFruit fruitJuniper;
	public static final IAlleleFruit fruitGooseberry;
	public static final IAlleleFruit fruitGoldenRaspberry;

	private static final List<IAlleleFruit> fruitAlleles;

	public static final IAlleleFruit fruitExtraApple;

	@Nullable
	private static List<IAlleleFruit> fruitAllelesWithModels;

	static {
		ItemStack cocoaBean = new ItemStack(Items.COCOA_BEANS);

		fruitAlleles = new ArrayList<>(List.of(
				fruitNone = new AlleleFruit(
						"none",
						new FruitProviderNone("for.fruits.none", NONE)
						),

				fruitApple = new AlleleFruit(
						"apple",
						new FruitProviderRipening(
								"for.fruits.apple",
								POMES,
								new ItemStack(Items.APPLE),
								1.0F
								)
						.setColours(
								new Color(0xff2e2e),
								new Color(0xE3F49C)
								)
						.setOverlay("pomes")
						),
				fruitExtraApple = new AlleleFruit(
						"extra_apple",
						new FruitProviderRipening(
								"for.fruits.apple",
								POMES,
								new ItemStack(Items.APPLE),
								1.0F
								)
						.setRipeningPeriod(10)
						.setColours(
								new Color(16193046),
								new Color(7915859)
								)
						.setSprite(
								new ResourceLocation(
										Constants.ASSETS,
										"block/fruit/average"
										)
								)
						.setModID(Constants.ASSETS)
						),

				fruitCocoa = new AlleleFruit(
						"cocoa",
						new FruitProviderPod(
								"for.fruits.cocoa",
								JUNGLE,
								EnumPodType.COCOA,
								cocoaBean
								)
						),

				fruitChestnut = new AlleleFruit(
						"chestnut",
						new FruitProviderRipening(
								"for.fruits.chestnut",
								NUX,
								() -> EnumFruit.CHESTNUT.getStack(),
								1.0F
								)
						.setRipeningPeriod(6)
						.setColours(
								new Color(0x7f333d),
								new Color(0xc4d24a)
								)
						.setOverlay("nuts"),
						true
						),

				fruitWalnut = new AlleleFruit(
						"walnut",
						new FruitProviderRipening(
								"for.fruits.walnut",
								NUX,
								() -> EnumFruit.WALNUT.getStack(),
								1.0F
								)
						.setRipeningPeriod(8)
						.setColours(
								new Color(0xfba248),
								new Color(0xc4d24a)
								)
						.setOverlay("nuts"),
						true
						),

				fruitCherry = new AlleleFruit(
						"cherry",
						new FruitProviderRipening(
								"for.fruits.cherry",
								PRUNES,
								() -> EnumFruit.CHERRY.getStack(),
								1.0F
								)
						.setColours(
								new Color(0xff2e2e),
								new Color(0xc4d24a)
								)
						.setOverlay("berries"),
						true
						),

				fruitDates = new AlleleFruit(
						"dates",
						new FruitProviderPod(
								"for.fruits.dates",
								JUNGLE,
								EnumPodType.DATES,
								() -> EnumFruit.DATES.getStack(4)
								)
						),

				fruitPapaya = new AlleleFruit(
						"papaya",
						new FruitProviderPod(
								"for.fruits.papaya",
								JUNGLE,
								EnumPodType.PAPAYA,
								() -> EnumFruit.PAPAYA.getStack()
								)
						),

				fruitLemon = new AlleleFruit(
						"lemon",
						new FruitProviderRipening(
								"for.fruits.lemon",
								PRUNES,
								() -> EnumFruit.LEMON.getStack(),
								1.0F
								)
						.setColours(
								new Color(0xeeee00),
								new Color(0x99ff00)
								)
						.setOverlay("citrus"),
						true
						),

				fruitPlum = new AlleleFruit(
						"plum",
						new FruitProviderRipening(
								"for.fruits.plum",
								PRUNES,
								() -> EnumFruit.PLUM.getStack(),
								1.0F
								)
						.setColours(
								new Color(0x663446),
								new Color(0xeeff1a)
								)
						.setOverlay("plums"),
						true
						),

				fruitBlackthorn = createExtraFruit(
						"blackthorn", 10, 7180062, 14561129,
						"small", PRUNES, () -> EnumFruit.BLACKTHORN.getStack(1)
						),
				fruitCherryPlum = createExtraFruit(
						"cherry_plum", 10, 7180062, 15211595,
						"small", PRUNES, () -> EnumFruit.CHERRY_PLUM.getStack(1)
						),
				fruitPeach = createExtraFruit(
						"peach", 10, 7180062, 16424995,
						"average", PRUNES, () -> EnumFruit.PEACH.getStack(1)
						),
				fruitNectarine = createExtraFruit(
						"nectarine", 10, 7180062, 16405795,
						"average", PRUNES, () -> EnumFruit.NECTARINE.getStack(1)
						),
				fruitApricot = createExtraFruit(
						"apricot", 10, 7180062, 16437027,
						"average", PRUNES, () -> EnumFruit.APRICOT.getStack(1)
						),
				fruitAlmond = createExtraFruit(
						"almond", 10, 7180062, 9364342,
						"small", PRUNES, () -> EnumFruit.ALMOND.getStack(1)
						),
				fruitWildCherry = createExtraFruit(
						"wild_cherry", 10, 7180062, 16711680,
						"tiny", PRUNES, () -> EnumFruit.WILD_CHERRY.getStack(1)
						),
				fruitSourCherry = createExtraFruit(
						"sour_cherry", 10, 7180062, 10225963,
						"tiny", PRUNES, () -> EnumFruit.SOUR_CHERRY.getStack(1)
						),
				fruitBlackCherry = createExtraFruit(
						"black_cherry", 10, 7180062, 4852249,
						"tiny", PRUNES, () -> EnumFruit.BLACK_CHERRY.getStack(1)
						),
				fruitFig = createExtraFruit(
						"fig", 9, 14201186, 7094086,
						"small", PRUNES, () -> EnumFruit.FIG.getStack(1)
						),
				fruitElderberry = createExtraFruit(
						"elderberry", 9, 7444317, 5331779,
						"tiny", PRUNES, () -> EnumFruit.ELDERBERRY.getStack(1)
						),
				fruitOlive = createExtraFruit(
						"olive", 9, 8887861, 6444842,
						"small", PRUNES, () -> EnumFruit.OLIVE.getStack(1)
						),
				fruitOrange = createExtraFruit(
						"orange", 10, 3665987, 16749578,
						"average", CITRUS, () -> EnumFruit.ORANGE.getStack(1)
						),
				fruitManderin = createExtraFruit(
						"manderin", 10, 3665987, 16749578,
						"average", CITRUS, () -> EnumFruit.MANDERIN.getStack(1)
						),
				fruitTangerine = createExtraFruit(
						"tangerine", 10, 3665987, 16749578,
						"average", CITRUS, () -> EnumFruit.TANGERINE.getStack(1)
						),
				fruitSatsuma = createExtraFruit(
						"satsuma", 10, 3665987, 16749578,
						"average", CITRUS, () -> EnumFruit.SATSUMA.getStack(1)
						),
				fruitKeyLime = createExtraFruit(
						"key_lime", 10, 3665987, 10223428,
						"small", CITRUS, () -> EnumFruit.KEY_LIME.getStack(1)
						),
				fruitLime = createExtraFruit(
						"lime", 10, 3665987, 10223428,
						"average", CITRUS, () -> EnumFruit.LIME.getStack(1)
						),
				fruitFingerLime = createExtraFruit(
						"finger_lime", 10, 3665987, 11156280,
						"small", CITRUS, () -> EnumFruit.FINGER_LIME.getStack(1)
						),
				fruitPomelo = createExtraFruit(
						"pomelo", 10, 3665987, 6083402,
						"larger", CITRUS, () -> EnumFruit.POMELO.getStack(1)
						),
				fruitGrapefruit = createExtraFruit(
						"grapefruit", 10, 3665987, 16749578,
						"large", CITRUS, () -> EnumFruit.GRAPEFRUIT.getStack(1)
						),
				fruitKumquat = createExtraFruit(
						"kumquat", 10, 3665987, 16749578,
						"small", CITRUS, () -> EnumFruit.KUMQUAT.getStack(1)
						),
				fruitCitron = createExtraFruit(
						"citron", 10, 3665987, 16772192,
						"large", CITRUS, () -> EnumFruit.CITRON.getStack(1)
						),
				fruitBuddhaHand = createExtraFruit(
						"buddha_hand", 10, 3665987, 16772192,
						"large", CITRUS, () -> EnumFruit.BUDDHA_HAND.getStack(1)
						),
				fruitCrabapple = createExtraFruit(
						"crabapple", 10, 7915859, 16760140,
						"average", POMES, () -> EnumFruit.CRABAPPLE.getStack(1)
						),
				fruitMango = createExtraFruit(
						"mango", 10, 6654997, 15902262,
						"average", POMES, () -> EnumFruit.MANGO.getStack(1)
						),
				fruitPear = createExtraFruit(
						"pear", 10, 10456913, 10474833,
						"pear", POMES, () -> EnumFruit.PEAR.getStack(1)
						),
				fruitOsageOrange = createExtraFruit(
						"osange_orange", 10, 9934674, 10665767,
						"larger", POMES, () -> EnumFruit.OSANGE_ORANGE.getStack(1)
						),
				fruitBanana = createExtraPod(
						"banana",
						EnumPodType.BANANA,
						JUNGLE,
						() -> EnumFruit.BANANA.getStack(2)
						),
				fruitRedBanana = createExtraPod(
						"red_banana",
						EnumPodType.RED_BANANA,
						JUNGLE,
						() -> EnumFruit.RED_BANANA.getStack(2)
						),
				fruitPlantain = createExtraPod(
						"platain",
						EnumPodType.PLANTAIN,
						JUNGLE,
						() -> EnumFruit.PLANTAIN.getStack(2)
						),
				fruitCoffee = createExtraFruit(
						"coffee", 8, 7433501, 16273254,
						"tiny", JUNGLE, () -> EnumFruit.COFFEE.getStack(1)
						),
				fruitCoconut = createExtraPod(
						"coconut",
						EnumPodType.COCONUT,
						JUNGLE,
						() -> EnumFruit.COCONUT.getStack(1)
						),
				fruitCashew = createExtraFruit(
						"cashew", 8, 12879132, 15289111,
						"average", JUNGLE, () -> EnumFruit.CASHEW.getStack(1)
						),
				fruitAvocado = createExtraFruit(
						"avocado", 10, 10272370, 2170640,
						"pear", JUNGLE, () -> EnumFruit.AVOCADO.getStack(1)
						),
				fruitNutmeg = createExtraFruit(
						"nutmeg", 9, 14861101, 11305813,
						"tiny", JUNGLE, () -> EnumFruit.NUTMEG.getStack(1)
						),
				fruitAllspice = createExtraFruit(
						"allspice", 9, 15180922, 7423542,
						"tiny", JUNGLE, () -> EnumFruit.ALLSPICE.getStack(1)
						),
				fruitChilli = createExtraFruit(
						"chilli", 10, 7430757, 15145010,
						"small", JUNGLE, () -> EnumFruit.CHILLI.getStack(1)
						),
				fruitStarAnise = createExtraFruit(
						"star_anise", 8, 8733742, 13917189,
						"tiny", JUNGLE, () -> EnumFruit.STAR_ANISE.getStack(1)
						),
				fruitStarfruit = createExtraFruit(
						"starfruit", 10, 9814541, 15061550,
						"average", JUNGLE, () -> EnumFruit.STARFRUIT.getStack(1)
						),
				fruitCandlenut = createExtraFruit(
						"candlenut", 8, 8235123, 14600882,
						"small", JUNGLE, () -> EnumFruit.CANDLENUT.getStack(1)
						),
				fruitHazelnut = createExtraFruit(
						"hazelnut", 7, 8223006, 14463606,
						"small", NUX, () -> EnumFruit.HAZELNUT.getStack(1)
						),
				fruitButternut = createExtraFruit(
						"butternut", 7, 11712336, 16102498,
						"small", NUX, () -> EnumFruit.BUTTERNUT.getStack(1)
						),
				fruitBeechnut = createExtraFruit(
						"beechnut", 8, 14401148, 6241845,
						"tiny", NUX, () -> EnumFruit.BEECHNUT.getStack(1)
						),
				fruitPecan = createExtraFruit(
						"pecan", 8, 10660940, 15781769,
						"small", NUX, () -> EnumFruit.PECAN.getStack(1)
						),
				fruitBrazilNut = createExtraFruit(
						"brazil_nut", 10, 5875561, 9852208,
						"large", NUX, () -> EnumFruit.BRAZIL_NUT.getStack(4)
						),
				fruitAcorn = createExtraFruit(
						"acorn", 6, 7516710, 11364893,
						"tiny", NUX, () -> EnumFruit.ACORN.getStack(1)
						),
				fruitGingkoNut = createExtraFruit(
						"gingko_nut", 7, 9213787, 15063725,
						"tiny", NUX, () -> EnumFruit.GINGKO_NUT.getStack(1)
						),
				fruitClove = createExtraFruit(
						"clove", 9, 6847532, 11224133,
						"tiny", NUX, () -> EnumFruit.CLOVE.getStack(1)
						),
				fruitBlackcurrant = createExtraFruit(
						"blackcurrant", 8, 9407571, 4935251,
						"tiny", BERRY, () -> EnumFruit.BLACKCURRANT.getStack(2)
						),
				fruitRedcurrant = createExtraFruit(
						"redcurrant", 8, 13008910, 15080974,
						"tiny", BERRY, () -> EnumFruit.REDCURRANT.getStack(2)
						),
				fruitBlackberry = createExtraFruit(
						"blackberry", 8, 9399665, 4801393,
						"tiny", BERRY, () -> EnumFruit.BLACKBERRY.getStack(2)
						),
				fruitRaspberry = createExtraFruit(
						"raspberry", 8, 15520197, 14510449,
						"tiny", BERRY, () -> EnumFruit.RASPBERRY.getStack(2)
						),
				fruitBlueberry = createExtraFruit(
						"blueberry", 8, 10203799, 6329278,
						"tiny", BERRY, () -> EnumFruit.BLUEBERRY.getStack(2)
						),
				fruitCranberry = createExtraFruit(
						"cranberry", 8, 12232496, 14555696,
						"tiny", BERRY, () -> EnumFruit.CRANBERRY.getStack(2)
						),
				fruitJuniper = createExtraFruit(
						"juniper", 8, 10194034, 6316914,
						"tiny", BERRY, () -> EnumFruit.JUNIPER.getStack(2)
						),
				fruitGooseberry = createExtraFruit(
						"gooseberry", 8, 12164944, 12177232,
						"tiny", BERRY, () -> EnumFruit.GOOSEBERRY.getStack(2)
						),
				fruitGoldenRaspberry = createExtraFruit(
						"golden_raspberry", 8, 12496955, 15970363,
						"tiny", BERRY, () -> EnumFruit.GOLDEN_RASPBERRY.getStack(2)
						)

				));
	}

	public static void registerAlleles() {
		for (IAlleleFruit fruitAllele : fruitAlleles) {
			AlleleManager.alleleRegistry.registerAllele(
					fruitAllele,
					EnumTreeChromosome.FRUITS
					);
		}

		AlleleManager.alleleRegistry.registerFruitFamily(BERRY);
		AlleleManager.alleleRegistry.registerFruitFamily(CITRUS);
		if (Config.alterLemon) {
			((FruitProviderNone) fruitLemon.getProvider()).setFamily(CITRUS);
		}
	}

	public static List<IAlleleFruit> getFruitAlleles() {
		return fruitAlleles;
	}

	public static List<IAlleleFruit> getFruitAllelesWithModels() {
		if (fruitAllelesWithModels == null) {
			fruitAllelesWithModels = new ArrayList<>();

			for (IAllele allele : AlleleManager.alleleRegistry
					.getRegisteredAlleles(EnumTreeChromosome.FRUITS)) {

				if (allele instanceof IAlleleFruit alleleFruit
						&& alleleFruit.getModelName() != null) {
					fruitAllelesWithModels.add(alleleFruit);
				}
			}
		}

		return fruitAllelesWithModels;
	}

	private static IAlleleFruit createExtraFruit(
			String name,
			int ripeningPeriod,
			int unripeColor,
			int ripeColor,
			String sprite,
			IFruitFamily family,
			Supplier<ItemStack> product
			) {
		FruitProviderRipening provider = new FruitProviderRipening(
				"for.fruits." + name,
				family,
				product,
				1.0F
				)
				.setRipeningPeriod(ripeningPeriod)
				.setColours(
						new Color(ripeColor),
						new Color(unripeColor)
						)
				.setSprite(
						new ResourceLocation(
								Constants.ASSETS,
								"block/fruit/" + sprite
								)
						)
				.setModID(Constants.ASSETS);

		return new AlleleFruit(name, provider);
	}

	private static IAlleleFruit createExtraPod(
			String name,
			EnumPodType type,
			IFruitFamily family,
			Supplier<ItemStack> product
			) {

		FruitProviderPod provider = new FruitProviderPod(
				"for.fruits." + name,
				family,
				type,
				product
				)
				.setModID(Constants.ASSETS)
				.setUseSappinessForSpawn(true);

		return new AlleleFruit(name, provider);
	}
}


package dragonshoard.arboretum.core.items;

import java.util.Locale;

import dragonshoard.arboretum.core.utils.OreDictUtil;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

public class ItemFruit extends ItemForestry {

	private static final String FRUIT_TAG = "ForestryFruit";

	public enum EnumFruit {
		CHERRY(OreDictUtil.CROP_CHERRY),
		WALNUT(OreDictUtil.CROP_WALNUT),
		CHESTNUT(OreDictUtil.CROP_CHESTNUT),
		LEMON(OreDictUtil.CROP_LEMON),
		PLUM(OreDictUtil.CROP_PLUM),
		DATES(OreDictUtil.CROP_DATE),
		PAPAYA(OreDictUtil.CROP_PAPAYA),

		BLACKTHORN("cropBlackthorn"),
		CHERRY_PLUM("cropPlum"),
		PEACH("cropPeach"),
		NECTARINE("cropPeach"),
		APRICOT("cropApricot"),
		ALMOND("cropAlmond"),
		WILD_CHERRY("cropCherry"),
		SOUR_CHERRY("cropCherry"),
		BLACK_CHERRY("cropCherry"),
		FIG("cropFig"),
		ELDERBERRY("cropElderberry"),
		OLIVE("cropOlive"),

		ORANGE("cropOrange"),
		MANDERIN("cropOrange"),
		TANGERINE("cropTangerine"),
		SATSUMA("cropSatsuma"),
		KEY_LIME("cropKeyLime"),
		LIME("cropLime"),
		FINGER_LIME("cropLime"),
		POMELO("cropPomelo"),
		GRAPEFRUIT("cropGrapefruit"),
		KUMQUAT("cropKumquat"),
		CITRON("cropCitron"),
		BUDDHA_HAND("cropBuddhaHand"),

		CRABAPPLE("cropApple"),
		MANGO("cropMango"),
		PEAR("cropPear"),
		OSANGE_ORANGE("cropOsangeOrange"),

		BANANA("cropBanana"),
		RED_BANANA("cropBanana"),
		PLANTAIN("cropPlantain"),
		COFFEE("cropCoffee"),
		COCONUT("cropCoconut"),
		CASHEW("cropCashew"),
		AVOCADO("cropAvocado"),
		NUTMEG("cropNutmeg"),
		ALLSPICE("cropAllspice"),
		CHILLI("cropChilli"),
		STAR_ANISE("cropStarAnise"),
		STARFRUIT("cropStarfruit"),
		CANDLENUT("cropCandlenut"),

		HAZELNUT("cropHazelnut"),
		BUTTERNUT("cropButternut"),
		BEECHNUT("cropBeechnut"),
		PECAN("cropPecan"),
		BRAZIL_NUT("cropBrazilNut"),
		ACORN("cropAcorn"),
		GINGKO_NUT("cropGingkoNut"),
		CLOVE("cropClove"),

		BLACKCURRANT("cropBlackcurrant"),
		REDCURRANT("cropRedcurrant"),
		BLACKBERRY("cropBlackberry"),
		RASPBERRY("cropRaspberry"),
		BLUEBERRY("cropBlueberry"),
		CRANBERRY("cropCranberry"),
		JUNIPER("cropJuniper"),
		GOOSEBERRY("cropGooseberry"),
		GOLDEN_RASPBERRY("cropGoldenRaspberry"),
		SAND_PEAR("cropSandPear"),
		PAPAYIMAR("cropPapayimar");

		public static final EnumFruit[] VALUES = values();

		private final String oreDict;

		EnumFruit(String oreDict) {
			this.oreDict = oreDict;
		}

		public ItemStack getStack() {
			return getStack(1);
		}

		public ItemStack getStack(int amount) {
			return ItemFruit.createStack(this, amount);
		}

		public String getOreDict() {
			return oreDict;
		}

		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}

		public int getNutrition() {
			return switch (this) {
			case CRABAPPLE, KUMQUAT, LIME, WILD_CHERRY,
			SOUR_CHERRY, BLACK_CHERRY, KEY_LIME,
			SAND_PEAR, HAZELNUT, PLANTAIN, FIG,
			BLACKCURRANT, REDCURRANT, BLACKBERRY,
			RASPBERRY, BLUEBERRY, GOOSEBERRY,
			GOLDEN_RASPBERRY, COCONUT, AVOCADO,
			CHILLI, STARFRUIT -> 2;

			case BLACKTHORN, CHERRY_PLUM, SATSUMA,
			BUDDHA_HAND, CITRON, FINGER_LIME,
			MANDERIN, NECTARINE, POMELO,
			TANGERINE -> 3;

			case ORANGE, APRICOT, GRAPEFRUIT, PEACH,
			PEAR, BANANA, RED_BANANA, MANGO -> 4;

			case ALMOND, BUTTERNUT, ELDERBERRY,
			OLIVE, GINGKO_NUT, OSANGE_ORANGE -> 1;

			case PAPAYIMAR -> 8;

			case BEECHNUT, PECAN, BRAZIL_NUT, ACORN,
			COFFEE, CLOVE, JUNIPER, CASHEW,
			NUTMEG, ALLSPICE, STAR_ANISE,
			CANDLENUT -> 0;

			default -> 1;
			};
		}

	}
	public ItemFruit() {
		super(new Item.Properties().food(
				new FoodProperties.Builder()
				.nutrition(1)
				.saturationMod(0.2F)
				.build()
				));


	}

	/**
	 * Creates a stack of the requested fruit variant.
	 * The variant is stored in the stack's tag.
	 */
	public static ItemStack createStack(EnumFruit fruit, int amount) {
		ItemStack stack = new ItemStack(ItemRegistration.FRUITS.get(), amount);

		CompoundTag tag = stack.getOrCreateTag();
		tag.putString(FRUIT_TAG, fruit.getSerializedName());
		tag.putInt("CustomModelData", fruit.ordinal() + 1);

		return stack;
	}

	/**
	 * Returns the fruit variant stored on the stack.
	 * Unmarked stacks default to cherries for compatibility.
	 */
	public static EnumFruit getFruit(ItemStack stack) {
		if (stack.isEmpty()) {
			return EnumFruit.CHERRY;
		}

		CompoundTag tag = stack.getTag();

		if (tag == null || !tag.contains(FRUIT_TAG)) {
			return EnumFruit.CHERRY;
		}

		String name = tag.getString(FRUIT_TAG);

		for (EnumFruit fruit : EnumFruit.VALUES) {
			if (fruit.getSerializedName().equals(name)) {
				return fruit;
			}
		}

		return EnumFruit.CHERRY;
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable(
				getDescriptionId(stack) + "." + getFruit(stack).getSerializedName()
				);
	}

	@Override
	public String getDescriptionId(ItemStack stack) {
		return super.getDescriptionId();
	}


	@Override
	public FoodProperties getFoodProperties(
			ItemStack stack,
			LivingEntity entity) {

		int nutrition = getFruit(stack).getNutrition();

		return new FoodProperties.Builder()
				.nutrition(nutrition)
				.saturationMod(nutrition / 10.0F)
				.build();
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 8 + getFruit(stack).getNutrition() * 2;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.EAT;
	}

}

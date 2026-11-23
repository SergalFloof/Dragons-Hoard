
package dragonshoard.binnie.extratrees.items;

import dragonshoard.binnie.extratrees.liquid.Juice;
import dragonshoard.binnie.extratrees.modules.ModuleCore;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.items.IItemMiscProvider;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.registration.ItemRegistration;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public enum Food implements IItemMiscProvider {

    CRABAPPLE(2, crops("Apple", "Crabapple"), tags("listAllfruit")),
    ORANGE(4, crops("Orange"), tags("listAllfruit", "listAllcitrus")),
    KUMQUAT(2, crops("Kumquat"), tags("listAllfruit")),
    LIME(2, crops("Lime"), tags("listAllfruit", "listAllcitrus")),
    WILD_CHERRY(2, crops("Cherry", "WildCherry"), tags("listAllfruit")),
    SOUR_CHERRY(2, crops("Cherry", "SourCherry"), tags("listAllfruit")),
    BLACK_CHERRY(2, crops("Cherry", "BlackCherry"), tags("listAllfruit")),
    Blackthorn(3, crops("Blackthorn"), tags("listAllfruit", "listAllberry")),
    CHERRY_PLUM(3, crops("Plum", "CherryPlum"), tags("listAllfruit")),
    ALMOND(1, crops("Almond"), tags("listAllnut")),
    APRICOT(4, crops("Apricot"), tags("listAllfruit")),
    GRAPEFRUIT(4, crops("Grapefruit"), tags("listAllfruit", "listAllcitrus")),
    PEACH(4, crops("Peach"), tags("listAllfruit")),
    SATSUMA(3, crops("Satsuma", "Orange"), tags("listAllfruit", "listAllcitrus")),
    BUDDHA_HAND(3, crops("BuddhaHand", "Citron"), tags("listAllfruit", "listAllcitrus")),
    CITRON(3, crops("Citron"), tags("listAllfruit", "listAllcitrus")),
    FINGER_LIME(3, crops("Lime", "FingerLime"), tags("listAllfruit", "listAllcitrus")),
    KEY_LIME(2, crops("KeyLime", "Lime"), tags("listAllfruit", "listAllcitrus")),
    MANDERIN(3, crops("Orange", "Manderin"), tags("listAllfruit", "listAllcitrus")),
    NECTARINE(3, crops("Peach", "Nectarine"), tags("listAllfruit")),
    POMELO(3, crops("Pomelo"), tags("listAllfruit")),
    TANGERINE(3, crops("Tangerine", "Orange"), tags("listAllfruit", "listAllcitrus")),
    PEAR(4, crops("Pear"), tags("listAllfruit")),
    SAND_PEAR(2, crops("SandPear"), tags("listAllfruit")),
    HAZELNUT(2, crops("Hazelnut"), tags("listAllnut")),
    BUTTERNUT(1, crops("Butternut", "Walnut"), tags("listAllnut")),
    BEECHNUT(0, crops("Beechnut"), tags("listAllnut")),
    PECAN(0, crops("Pecan"), tags("listAllnut")),
    BANANA(4, crops("Banana"), tags("listAllfruit")),
    RED_BANANA(4, crops("RedBanana", "Banana"), tags("listAllfruit")),
    PLANTAIN(2, crops("Plantain"), tags("listAllfruit")),
    BRAZIL_NUT(0, crops("BrazilNut"), tags("listAllnut")),
    FIG(2, crops("Fig"), tags("listAllfruit")),
    ACORN(0, crops("Acorn"), tags("listAllnut")),
    ELDERBERRY(1, crops("Elderberry"), tags("listAllfruit", "listAllberry")),
    OLIVE(1, crops("Olive")),
    GINGKO_NUT(1, crops("GingkoNut"), tags("listAllspice")),
    COFFEE(0, crops("Coffee")),
    OSANGE_ORANGE(1, crops("OsangeOrange"), tags("listAllfruit", "listAllcitrus")),
    CLOVE(0, crops("Clove"), tags("listAllspice")),
    PAPAYIMAR(8, crops("Papayimar")),
    BLACKCURRANT(2, crops("Blackcurrant"), tags("listAllfruit", "listAllberry")),
    REDCURRANT(2, crops("Redcurrant"), tags("listAllfruit", "listAllberry")),
    BLACKBERRY(2, crops("Blackberry"), tags("listAllfruit", "listAllberry")),
    RASPBERRY(2, crops("Raspberry"), tags("listAllfruit", "listAllberry")),
    BLUEBERRY(2, crops("Blueberry"), tags("listAllfruit", "listAllberry")),
    CRANBERRY(2, crops("Cranberry"), tags("listAllfruit", "listAllberry")),
    JUNIPER(0, crops("Juniper"), tags("listAllfruit")),
    GOOSEBERRY(2, crops("Gooseberry"), tags("listAllfruit", "listAllberry")),
    GOLDEN_RASPBERRY(2, crops("GoldenRaspberry", "Goldenraspberry"), tags("listAllfruit", "listAllberry")),
    COCONUT(2, crops("Coconut"), tags("listAllnut")),
    CASHEW(0, crops("Cashew"), tags("listAllnut")),
    AVOCADO(2, crops("Avocado"), tags("listAllfruit")),
    NUTMEG(0, crops("Nutmeg"), tags("listAllspice")),
    ALLSPICE(0, crops("Allspice"), tags("listAllspice")),
    CHILLI(2, crops("Chilli", "Chilipepper"), tags("listAllpepper")),
    STAR_ANISE(0, crops("Staranise", "StarAnise"), tags("listAllspice")),
    MANGO(4, crops("Mango"), tags("listAllfruit")),
    STARFRUIT(2, crops("Starfruit"), tags("listAllfruit")),
    CANDLENUT(0, crops("Candlenut", "Candleberry", "Candle"), tags("listAllnut"));

    public static final Food[] VALUES = values();

    private static final String FOOD_TAG = "Food";

    private final int hunger;
    private final String[] cropNames;
    private final List<String> oreEntries;
    private final List<String> ores = new ArrayList<>();

    Food(int hunger, String[] cropNames, String... oreEntries) {
        this.hunger = hunger;
        this.cropNames = cropNames;
        this.oreEntries = List.of(oreEntries);
    }

    private static String[] crops(String... names) {
        return names;
    }

    private static String[] tags(String... names) {
        return names;
    }

    /**
     * Populates the legacy crop and ore-dictionary names retained by this enum.
     *
     * Actual Forge item-tag registration is data-driven in modern Minecraft
     * and must be supplied through tag JSON files.
     */
    public static void registerOreDictionary() {
        for (Food food : values()) {
            food.ores.clear();

            for (String cropName : food.cropNames) {
                food.ores.add("crop" + cropName);
            }
        }
    }

    public int getHealth() {
        return this.hunger;
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public String getDisplayName(ItemStack stack) {
        return Translator.translateToLocal(
                "extratrees.item.food." + this.name().toLowerCase(Locale.ROOT)
        );
    }

    @Override
    public ItemStack get(int amount) {
        ItemStack stack = new ItemStack(ModuleCore.itemFood, amount);
        stack.getOrCreateTag().putInt(FOOD_TAG, this.ordinal());
        return stack;
    }

    @Override
    public String getModelPath() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addInformation(List<String> tooltip) {
    }

    public void addJuice(Juice juice, int time, int amount, int mulch) {
        addJuice(time, amount, mulch);
    }

    public void addJuice(int time, int amount, int mulch) {
        RecipeManagers.squeezerManager.addRecipe(
                time,
                this.get(1),
                Fluids.JUICE.getFluid(amount),
                new ItemStack(ItemRegistration.MULCH.get()),
                mulch
        );
    }

    public void addOil(int time, int amount, int mulch) {
        RecipeManagers.squeezerManager.addRecipe(
                time,
                this.get(1),
                Fluids.SEED_OIL.getFluid(amount),
                new ItemStack(ItemRegistration.MULCH.get()),
                mulch
        );
    }

    public Collection<String> getOres() {
        return this.ores;
    }

    /**
     * Returns the former OreDictionary category names for later conversion
     * into modern item tags.
     */
    public Collection<String> getOreEntries() {
        return this.oreEntries;
    }
}

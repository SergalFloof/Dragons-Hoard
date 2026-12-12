
package dragonshoard.forestry.api.arboriculture;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

import dragonshoard.forestry.core.config.Constants;

public enum EnumForestryWoodType implements IWoodType {
    // Forestry woods
    LARCH,
    TEAK,
    ACACIA,
    LIME,
    CHESTNUT,
    WENGE,
    BAOBAB,
    SEQUOIA(4.0F),
    KAPOK,
    EBONY,
    MAHOGANY,
    BALSA(1.0F),
    WILLOW,
    WALNUT,
    GREENHEART(7.5F),
    CHERRY,
    MAHOE,
    POPLAR,
    PALM,
    PAPAYA,
    PINE(3.0F),
    PLUM,
    MAPLE,
    CITRUS,
    GIGANTEUM(4.0F),
    IPE,
    PADAUK,
    COCOBOLO,
    ZEBRAWOOD,

    // Additional Forestry wood species
    APPLE(true),
    FIG(true),
    BUTTERNUT(true),
    WHITEBEAM(true),
    ROWAN(true),
    HEMLOCK(true),
    ASH(true),
    ALDER(true),
    BEECH(true),
    HAWTHORN(true),
    BANANA(true),
    YEW(true),
    CYPRESS(true),
    FIR(true),
    HAZEL(true),
    HICKORY(true),
    ELM(true),
    ELDER(true),
    HOLLY(true),
    HORNBEAM(true),
    CEDAR(true),
    OLIVE(true),
    SWEETGUM(true),
    LOCUST(true),
    PEAR(true),
    MACLURA(true),
    BRAZILWOOD(true),
    LOGWOOD(true),
    ROSEWOOD(true),
    PURPLEHEART(true),
    IROKO(true),
    GINGKO(true),
    EUCALYPTUS(true),
    BOX(true),
    SYZGIUM(true),
    PINKIVORY(true),
    CINNAMON(true, false),
    SHRUB_LOG(5.0F, false, false),

    // Alternate Eucalyptus log variants
    EUCALYPTUS2(true, false),
    EUCALYPTUS3(true, false);

    public static final float DEFAULT_HARDNESS = 2.0F;
    public static final EnumForestryWoodType[] VALUES = values();
    
    public static final EnumForestryWoodType[] PRODUCT_VALUES =
            Arrays.stream(VALUES)
                    .filter(EnumForestryWoodType::hasProducts)
                    .toArray(EnumForestryWoodType[]::new);

    private final float hardness;
    private final boolean usesAdditionalWoodTextures;
    private final boolean hasProducts;

    EnumForestryWoodType() {
        this(DEFAULT_HARDNESS, false, true);
    }

    EnumForestryWoodType(float hardness) {
        this(hardness, false, true);
    }

    EnumForestryWoodType(boolean usesAdditionalWoodTextures) {
        this(DEFAULT_HARDNESS, usesAdditionalWoodTextures, true);
    }

    EnumForestryWoodType(boolean usesAdditionalWoodTextures, boolean hasProducts) {
        this(DEFAULT_HARDNESS, usesAdditionalWoodTextures, hasProducts);
    }

    EnumForestryWoodType(float hardness, boolean usesAdditionalWoodTextures, boolean hasProducts) {
        this.hardness = hardness;
        this.usesAdditionalWoodTextures = usesAdditionalWoodTextures;
        this.hasProducts = hasProducts;
    }

    @Override
    public float getHardness() {
        return hardness;
    }

    public boolean usesAdditionalWoodTextures() {
        return usesAdditionalWoodTextures;
    }

    public boolean hasProducts() {
        return hasProducts;
    }

    public static EnumForestryWoodType getRandom(Random random) {
        return VALUES[random.nextInt(VALUES.length)];
    }

    @Override
    public String toString() {
        return super.toString().toLowerCase(Locale.ENGLISH);
    }

    public String getName() {
        return toString();
    }

    @Override
    public int getMetadata() {
        return ordinal();
    }

    public static EnumForestryWoodType byMetadata(int meta) {
        if (meta < 0 || meta >= VALUES.length) {
            meta = 0;
        }
        return VALUES[meta];
    }

    @Override
    public String getPlankTexture() {
        String plankName = getName();
        if (plankName.equals("eucalyptus2") || plankName.equals("eucalyptus3")) {
            plankName = "eucalyptus";
        }
        return Constants.ASSETS + ":block/wood/planks." + plankName;
    }

    @Override
    public String getDoorLowerTexture() {
        // Additional tree species have no dedicated door sheet. Reuse the
        // complete legacy door texture rather than mapping a plank sheet onto
        // the door's split upper/lower UV layout.
        return usesAdditionalWoodTextures
                ? Constants.ASSETS + ":block/doors/acacia_lower"
                : Constants.ASSETS + ":block/doors/" + getName() + "_lower";
    }

    @Override
    public String getDoorUpperTexture() {
        return usesAdditionalWoodTextures
                ? Constants.ASSETS + ":block/doors/acacia_upper"
                : Constants.ASSETS + ":block/doors/" + getName() + "_upper";
    }

    @Override
    public String getBarkTexture() {
        if (usesAdditionalWoodTextures) {
            String logName = getName();
            if (logName.equals("eucalyptus2") || logName.equals("eucalyptus3")) {
                logName = "eucalyptus";
            }
            return Constants.ASSETS + ":block/logs/" + logName + "_bark";
        }
        return "forestry:blocks/wood/bark." + getName();
    }

    @Override
    public String getHeartTexture() {
        if (usesAdditionalWoodTextures) {
            String logName = getName();
            if (logName.equals("eucalyptus2") || logName.equals("eucalyptus3")) {
                logName = "eucalyptus";
            }
            return Constants.ASSETS + ":block/logs/" + logName + "_trunk";
        }
        return "forestry:blocks/wood/heart." + getName();
    }

    @Override
    public String getSerializedName() {
        return getName();
    }
}

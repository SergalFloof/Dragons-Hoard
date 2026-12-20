
package dragonshoard.arboretum.apiculture.items;

import java.awt.Color;
import java.util.Locale;

import net.minecraft.util.StringRepresentable;

public enum EnumHoneyComb implements StringRepresentable {

    // Original Forestry combs
    HONEY(new Color(0xe8d56a), new Color(0xffa12b)),
    COCOA(new Color(0x674016), new Color(0xffb62b), true),
    SIMMERING(new Color(0x981919), new Color(0xffb62b)),
    STRINGY(new Color(0xc8be67), new Color(0xbda93e)),
    FROZEN(new Color(0xf9ffff), new Color(0xa0ffff)),
    DRIPPING(new Color(0xdc7613), new Color(0xffff00)),
    SILKY(new Color(0x508907), new Color(0xddff00)),
    PARCHED(new Color(0xdcbe13), new Color(0xffff00)),
    MYSTERIOUS(new Color(0x161616), new Color(0xe099ff), true),
    IRRADIATED(new Color(0xeafff3), new Color(0xeeff00), true),
    POWDERY(new Color(0xe4e4e4), new Color(0xffffff), true),
    REDDENED(new Color(0x4b0000), new Color(0x6200e7), true),
    DARKENED(new Color(0x353535), new Color(0x33ebcb), true),
    OMEGA(new Color(0x191919), new Color(0x6dcff6), true),
    WHEATEN(new Color(0xfeff8f), new Color(0xffffff), true),
    MOSSY(new Color(0x2a3313), new Color(0x7e9939)),
    MELLOW(new Color(0x886000), new Color(0xfff960)),

    // ExtraBees basic combs
    BARREN(new Color(0x736c44), new Color(0xc2bea7)),
    ROTTEN(new Color(0x3e5221), new Color(0xb1cc89)),
    BONE(new Color(0xc4c4af), new Color(0xdedec1)),
    STONE(new Color(0x8c8c91), new Color(0xc6c6cc)),
    COAL(new Color(3682590), new Color(10392696)),
    WATER(new Color(7973065), new Color(2568911)),
    MILK(new Color(16777215), new Color(14145991)),
    FRUIT(new Color(14372706), new Color(8202548)),
    SEED(new Color(7457902), new Color(3428147)),
    ALCOHOL(new Color(14604622), new Color(4293921)),
    REDSTONE(new Color(15077392), new Color(16422550)),
    RESIN(new Color(13208064), new Color(16762703)),
    CLAY(new Color(11583702), new Color(7034426)),
    OLD(new Color(11769444), new Color(4535060)),
    FUNGAL(new Color(2856003), new Color(7234891)),

    // Metal combs
    IRON(new Color(11038808), new Color(3552564)),
    GOLD(new Color(15125515), new Color(3552564)),
    COPPER(new Color(13722376), new Color(3552564)),
    TIN(new Color(12431805), new Color(3552564)),
    SILVER(new Color(14408667), new Color(3552564)),
    BRONZE(new Color(0xcd7f32), new Color(0x8c552d)),
    LEAD(new Color(10125468), new Color(3552564)),
    BRASS(new Color(0xd5b56a), new Color(0xb5a642)),
    ELECTRUM(new Color(0xf0d878), new Color(0xc5a45b)),
    ZINC(new Color(15592447), new Color(3552564)),
    TITANIUM(new Color(11578083), new Color(3552564)),
    TUNGSTEN(new Color(1249812), new Color(3552564)),
    STEEL(new Color(0xa9a9a9), new Color(0x686868)),
    PLATINUM(new Color(10125468), new Color(3552564)),
    NICKEL(new Color(16768764), new Color(3552564)),
    INVAR(new Color(0xb0aa9a), new Color(0x77766e)),

    // Refined and specialty combs
    CREOSOTE(new Color(12429911), new Color(10256652)),
    LATEX(new Color(11051653), new Color(5854529)),
    ACIDIC(new Color(1374014), new Color(3441987)),
    VENOMOUS(new Color(16724991), new Color(8198269)),
    SLIME(new Color(8442245), new Color(3884860)),
    BLAZE(new Color(16763904), new Color(16738816)),
    COFFEE(new Color(11763531), new Color(5519389)),
    GLACIAL(new Color(13366002), new Color(5146503)),
    CITRUS(new Color(0xf5e65c), new Color(0xe8a317)),
    SHADOW(new Color(3545141), new Color(0)),
    GLOWSTONE(new Color(14730249), new Color(10919006)),
    SALTPETER(new Color(14730249), new Color(10919006)),

    // Gemstone combs
    LAPIS(new Color(4009179), new Color(3552564)),
    EMERALD(new Color(1900291), new Color(3552564)),
    RUBY(new Color(14024704), new Color(3552564)),
    SAPPHIRE(new Color(673791), new Color(3552564)),
    DIAMOND(new Color(8371706), new Color(3552564)),

    // Dye combs
    RED(new Color(16711680), new Color(13388876)),
    YELLOW(new Color(16768256), new Color(15066419)),
    BLUE(new Color(8959), new Color(10072818)),
    GREEN(new Color(39168), new Color(6717235)),
    BLACK(new Color(5723991), new Color(1644825)),
    WHITE(new Color(16777215), new Color(14079702)),
    BROWN(new Color(6042895), new Color(8349260)),
    ORANGE(new Color(16751872), new Color(15905331)),
    CYAN(new Color(65509), new Color(5020082)),
    PURPLE(new Color(11403519), new Color(11691749)),
    GRAY(new Color(12237498), new Color(5000268)),
    LIGHTBLUE(new Color(40447), new Color(10072818)),
    PINK(new Color(16744671), new Color(15905484)),
    LIMEGREEN(new Color(65288), new Color(8375321)),
    MAGENTA(new Color(16711884), new Color(15040472)),
    LIGHTGRAY(new Color(13224393), new Color(10066329)),

    // Additional Forestry and ExtraBees combs
    COMPOST(new Color(0x423308), new Color(0x6b5e3b)),
    SAWDUST(new Color(0xbfaa71), new Color(0xf2d37e)),
    PULP(new Color(0xD9C39A), new Color(0xA68A64)),
    MULCH(new Color(0xA18A62), new Color(0x66513A)),
    QUARTZ(new Color(0xb9b4aa), new Color(0xe8e4d8)),
    CERTUS(new Color(0x3947c3), new Color(0xc5d2ff)),
    ENDERPEARL(new Color(0x0325de), new Color(0x349966));

    public static final EnumHoneyComb[] VALUES = values();

    public final String name;
    public final int primaryColor;
    public final int secondaryColor;

    private final boolean secret;
    private boolean active = true;

    EnumHoneyComb(Color primary, Color secondary) {
        this(primary, secondary, false);
    }

    EnumHoneyComb(Color primary, Color secondary, boolean secret) {
        this.name = toString().toLowerCase(Locale.ENGLISH);
        this.primaryColor = primary.getRGB();
        this.secondaryColor = secondary.getRGB();
        this.secret = secret;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public boolean isSecret() {
        return this.secret;
    }

    public static EnumHoneyComb get(int meta) {
        if (meta < 0 || meta >= VALUES.length) {
            meta = 0;
        }

        return VALUES[meta];
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

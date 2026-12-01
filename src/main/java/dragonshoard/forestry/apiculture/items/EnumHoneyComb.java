package dragonshoard.forestry.apiculture.items;

import java.awt.Color;
import java.util.Locale;

import net.minecraft.util.StringRepresentable;

public enum EnumHoneyComb implements StringRepresentable {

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

    BARREN(new Color(0xc2bea7), new Color(0x736c44)),
    ROTTEN(new Color(0xb1cc89), new Color(0x3e5221)),
    BONE(new Color(0xdedec1), new Color(0xc4c4af)),
    STONE(new Color(0xc6c6cc), new Color(0x8c8c91)),
    COMPOST(new Color(0x6b5e3b), new Color(0x423308)),
    SAWDUST(new Color(0xf2d37e), new Color(0xbfaa71)),
    PULP(new Color(0xA68A64), new Color(0xD9C39A)),
    MULCH(new Color(0x66513A), new Color(0xA18A62)),
    QUARTZ(new Color(0xe8e4d8), new Color(0xb9b4aa)),
    CERTUS(new Color(0xc5d2ff), new Color(0x3947c3)),
    ENDERPEARL(new Color(0x349966), new Color(0x0325de));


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
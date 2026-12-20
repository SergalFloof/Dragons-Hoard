package dragonshoard.arboretum.apiculture.items;

import java.awt.Color;
import java.util.Locale;

import dragonshoard.arboretum.core.items.ItemOverlay;
import net.minecraft.world.item.ItemStack;

public enum EnumHoneyDrop implements ItemOverlay.IOverlayInfo {
	HONEY(new Color(0xecb42d), new Color(0xe8c814)),
	CHARGED(new Color(0x800505), new Color(0x9c0707), true),
	OMEGA(new Color(0x191919), new Color(0x4a8ca7), true),
	ACID(new Color(4961601), new Color(4841020)),
	POISON(new Color(13698745), new Color(16712674)),
	APPLE(new Color(13062738), new Color(13183530)),
	ICE(new Color(11462882), new Color(9895925)),
	MILK(new Color(14737632), new Color(16777215)),
	SEED(new Color(8176242), new Color(12762791)),
	ALCOHOL(new Color(14411853), new Color(10872909)),
    RED(new Color(13388876), new Color(16711680)),
    YELLOW(new Color(15066419), new Color(16768256)),
    BLUE(new Color(10072818), new Color(8959)),
    GREEN(new Color(6717235), new Color(39168)),
    BLACK(new Color(1644825), new Color(5723991)),
    WHITE(new Color(14079702), new Color(16777215)),
    BROWN(new Color(8349260), new Color(6042895)),
    ORANGE(new Color(15905331), new Color(16751872)),
    CYAN(new Color(5020082), new Color(65509)),
    PURPLE(new Color(11691749), new Color(11403519)),
    GRAY(new Color(5000268), new Color(12237498)),
    LIGHTBLUE(new Color(10072818), new Color(40447)),
    PINK(new Color(15905484), new Color(16744671)),
    LIMEGREEN(new Color(8375321), new Color(65288)),
    MAGENTA(new Color(15040472), new Color(16711884)),
    LIGHTGRAY(new Color(10066329), new Color(13224393));

	public static final EnumHoneyDrop[] VALUES = values();
	private ItemStack remnant = ItemStack.EMPTY;

	private final String name;
	private final int primaryColor;
	private final int secondaryColor;
	private final boolean secret;

	EnumHoneyDrop(Color primary, Color secondary) {
		this(primary, secondary, false);
	}

	EnumHoneyDrop(Color primary, Color secondary, boolean secret) {
		this.name = toString().toLowerCase(Locale.ENGLISH);
		this.primaryColor = primary.getRGB();
		this.secondaryColor = secondary.getRGB();
		this.secret = secret;
	}

	@Override
	public String getUid() {
		return name;
	}

	@Override
	public int getPrimaryColor() {
		return primaryColor;
	}

	@Override
	public int getSecondaryColor() {
		return secondaryColor;
	}

	@Override
	public boolean isSecret() {
		return secret;
	}
	public void setRemnant(ItemStack remnant) {
	    this.remnant = remnant.copy();
	}

	public ItemStack getRemnant() {
	    return this.remnant.copy();
	}
}

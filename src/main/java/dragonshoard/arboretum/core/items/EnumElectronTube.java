package dragonshoard.arboretum.core.items;

import java.awt.Color;
import java.util.Locale;

public enum EnumElectronTube implements ItemOverlay.IOverlayInfo {
	COPPER(new Color(0xe3b78e)),
	TIN(new Color(0xE6F8FF)),
	BRONZE(new Color(0xddc276)),
	IRON(new Color(0xCCCCCC)),
	GOLD(new Color(0xffff8b)),
	DIAMOND(new Color(0x8CF5E3)),
	OBSIDIAN(new Color(0x866bc0)),
	BLAZE(new Color(0xd96600), new Color(0xFFF87E)),
	RUBBER(new Color(0x444444)),
	EMERALD(new Color(0x00CC41)),
	APATITE(new Color(0x579CD9)),
	LAPIS(new Color(0x1c57c6)),
	ENDER(new Color(0x33adad), new Color(0x255661)),
	ORCHID(new Color(0x820208), new Color(0xc64f3f));

	public static final EnumElectronTube[] VALUES = values();

	private final String uid;
	private final int primaryColor;
	private final int secondaryColor;

	EnumElectronTube(Color secondaryColor) {
		this(secondaryColor, Color.WHITE);
	}

	EnumElectronTube(Color secondaryColor, Color primaryColor) {
		this.uid = toString().toLowerCase(Locale.ENGLISH);
		this.primaryColor = primaryColor.getRGB();
		this.secondaryColor = secondaryColor.getRGB();
	}

	@Override
	public String getUid() {
		return uid;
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
		// Keep these enum entries to preserve saved item overlay indices.
		// Their integrations are no longer loaded, so hide them from the creative tab.
		return this == RUBBER || this == ORCHID;
	}
}

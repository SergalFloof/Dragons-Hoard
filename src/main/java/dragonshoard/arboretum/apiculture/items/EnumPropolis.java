package dragonshoard.arboretum.apiculture.items;

import java.awt.Color;
import java.util.Locale;

import dragonshoard.arboretum.core.items.ItemOverlay;

public enum EnumPropolis implements ItemOverlay.IOverlayInfo {
	NORMAL(new Color(0xc5b24e)),
	STICKY(new Color(0xc68e57)),
	PULSATING(new Color(0x2ccdb1), true),
	SILKY(new Color(0xddff00)),
	WATER(new Color(2405321)),
	CREOSOTE(new Color(8877313));

	public static final EnumPropolis[] VALUES = values();

	private final String name;
	private final int primaryColor;
	private final boolean secret;

	EnumPropolis(Color color) {
		this(color, false);
	}

	EnumPropolis(Color color, boolean secret) {
		this.name = toString().toLowerCase(Locale.ENGLISH);
		this.primaryColor = color.getRGB();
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
		return 0;
	}

	@Override
	public boolean isSecret() {
		return secret;
	}
}

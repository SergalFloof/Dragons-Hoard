package dragonshoard.forestry.core.circuits;

import java.util.Locale;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.core.render.ColourProperties;

public enum EnumCircuitBoardType {
	BASIC(1),
	ENHANCED(2),
	REFINED(3),
	INTRICATE(4);

	private final int sockets;

	EnumCircuitBoardType(int sockets) {
		this.sockets = sockets;
	}

	public int getSockets() {
		return sockets;
	}

	@SideOnly(Side.CLIENT)
	public int getPrimaryColor() {
		return ColourProperties.INSTANCE.get("item.circuit." + name().toLowerCase(Locale.ENGLISH) + ".primary");
	}

	@SideOnly(Side.CLIENT)
	public int getSecondaryColor() {
		return ColourProperties.INSTANCE.get("item.circuit." + name().toLowerCase(Locale.ENGLISH) + ".secondary");
	}
}

package dragonshoard.arboretum.core.circuits;

import java.util.Locale;

import dragonshoard.arboretum.core.render.ColourProperties;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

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

	@OnlyIn(Dist.CLIENT)
	public int getPrimaryColor() {
		return ColourProperties.INSTANCE.get("item.circuit." + name().toLowerCase(Locale.ENGLISH) + ".primary");
	}

	@OnlyIn(Dist.CLIENT)
	public int getSecondaryColor() {
		return ColourProperties.INSTANCE.get("item.circuit." + name().toLowerCase(Locale.ENGLISH) + ".secondary");
	}
}

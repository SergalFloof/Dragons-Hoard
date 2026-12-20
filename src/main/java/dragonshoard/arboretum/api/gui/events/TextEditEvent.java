package dragonshoard.arboretum.api.gui.events;

import dragonshoard.arboretum.api.gui.IGuiElement;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TextEditEvent extends ValueChangedEvent<String> {
	public TextEditEvent(IGuiElement origin, String newValue, String oldValue) {
		super(origin, newValue, oldValue);
	}
}

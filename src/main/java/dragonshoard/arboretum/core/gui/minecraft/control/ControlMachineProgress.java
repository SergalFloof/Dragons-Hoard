package dragonshoard.arboretum.core.gui.minecraft.control;


import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.resource.textures.Texture;

public class ControlMachineProgress extends ControlProgress {
	public ControlMachineProgress(final IWidget parent, final int x, final int y, final Texture base, final Texture progress, final Alignment dir) {
		super(parent, x, y, base, progress, dir);
	}
}

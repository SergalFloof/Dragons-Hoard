package dragonshoard.arboretum.core.gui.controls.button;


import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.events.EventButtonClicked;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.core.client.gui.TextJustification;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class ControlButton extends Control {
	@Nullable
	private ControlText textWidget;
	@Nullable
	private String text;

	public ControlButton(final IWidget parent, final int x, final int y, final int width, final int height) {
		super(parent, x, y, width, height);
		this.addAttribute(Attribute.MOUSE_OVER);
		this.addSelfEventHandler(EventMouse.Down.class, event -> {
			ControlButton.this.callEvent(new EventButtonClicked(ControlButton.this.getWidget()));
			ControlButton.this.onMouseClick(event);
		});
	}

	public ControlButton(final IWidget parent, final int x, final int y, final int width, final int height, final String text) {
		this(parent, x, y, width, height);
		this.text = text;
		this.textWidget = new ControlText(this, this.getArea(), text, TextJustification.MIDDLE_CENTER);
	}

	protected void onMouseClick(final EventMouse.Down event) {
	}

	@Override
	public void onUpdateClient() {
		if (this.textWidget != null) {
			String text = this.getText();
			if (text != null) {
				this.textWidget.setValue(text);
			}
		}
	}

	@Nullable
	public String getText() {
		return this.text;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		Object texture = CraftGUITexture.BUTTON_DISABLED;
		if (this.isMouseOver()) {
			texture = CraftGUITexture.BUTTON_HIGHLIGHTED;
		} else if (this.isEnabled()) {
			texture = CraftGUITexture.BUTTON;
		}
		CraftGUI.RENDER.texture(texture, this.getArea());
	}
}


package dragonshoard.advancesolar.gui;

import dragonshoard.advancesolar.entity.TileEntitySolarPanel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SolarPanelScreen extends AbstractContainerScreen<SolarPanelMenu> {

	private static final ResourceLocation TEXTURE =
			new ResourceLocation(
					"dragons_hoard",
					"textures/gui/advanced_solar_panel.png");
	public SolarPanelScreen(
			SolarPanelMenu menu,
			Inventory inventory,
			Component title) {

		super(menu, inventory, title);

		this.imageWidth = 192;
		this.imageHeight = 168;
	}

	@Override
	protected void renderBg(
			GuiGraphics graphics,
			float partialTick,
			int mouseX,
			int mouseY) {

		// Draw the GUI background.
		graphics.blit(
				TEXTURE,
				this.leftPos,
				this.topPos,
				0,
				0,
				192,
				168,
				256,
				256);


		// Draw the blue stored-energy bar over the background in the GUI texture.
		int maxStorage = this.menu.getMaxStorage();
		int storage = this.menu.getStorage();

		if (maxStorage > 0) {
			float ratio = Math.min(
					1.0F,
					Math.max(0.0F, (float) storage / maxStorage));

			int barWidth = Math.round(25 * ratio);

			if (barWidth > 0) {
				graphics.blit(
						TEXTURE,
						this.leftPos + 19,
						this.topPos + 23,
						195,
						0,
						barWidth,
						12,
						256,
						256);
			}

		}

		// Draw the day indicator when generating during the day.
		if (this.menu.getGenerationState()
				== TileEntitySolarPanel.STATE_DAY) {

			graphics.blit(
					TEXTURE,
					this.leftPos + 24,
					this.topPos + 42,
					195,
					17,
					13,
					13,
					256,
					256);
		}

		// Draw the night indicator when generating at night or in rain.
		if (this.menu.getGenerationState()
				== TileEntitySolarPanel.STATE_NIGHT) {

			graphics.blit(
					TEXTURE,
					this.leftPos + 24,
					this.topPos + 42,
					210,
					17,
					13,
					13,
					256,
					256);
		}
	}


	@Override
	protected void renderLabels(
			GuiGraphics graphics,
			int mouseX,
			int mouseY) {

		int textColor = 0xE0E0E0;

		graphics.drawString(
				this.font,
				this.title,
				40,
				6,
				textColor,
				false);

		// Show maximum storage capacity only.
		graphics.drawString(
				this.font,
				Component.translatable(
						"dragons_hoard.gui.storage")
				.append(" " + this.menu.getMaxStorage()),
				55,
				22,
				textColor,
				false);

		// Show the highest power output this panel can produce.
		int maxOutput = Math.max(
				this.menu.getDayPower(),
				this.menu.getNightPower());

		graphics.drawString(
				this.font,
				Component.translatable(
						"dragons_hoard.gui.maxOutput")
				.append(" " + maxOutput + " AE/t"),
				55,
				34,
				textColor,
				false);

		// Show the output for the panel's current generation state.
		int currentOutput = switch (this.menu.getGenerationState()) {
		case TileEntitySolarPanel.STATE_DAY ->
		this.menu.getDayPower();
		case TileEntitySolarPanel.STATE_NIGHT ->
		this.menu.getNightPower();
		default -> 0;
		};

		graphics.drawString(
				this.font,
				Component.translatable(
						"dragons_hoard.gui.output")
				.append(" " + currentOutput + " AE/t"),
				55,
				46,
				textColor,
				false);
	}


	@Override
	public void render(
			GuiGraphics graphics,
			int mouseX,
			int mouseY,
			float partialTick) {

		this.renderBackground(graphics);
		super.render(graphics, mouseX, mouseY, partialTick);
		this.renderTooltip(graphics, mouseX, mouseY);
	}
}
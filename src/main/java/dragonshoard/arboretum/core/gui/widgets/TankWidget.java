
package dragonshoard.arboretum.core.gui.widgets;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IToolPipette;
import dragonshoard.arboretum.core.fluids.Fluids;
import dragonshoard.arboretum.core.fluids.StandardTank;
import dragonshoard.arboretum.core.gui.IContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import dragonshoard.arboretum.farming.gui.ContainerFarm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

/**
 * Slot for liquid tanks.
 */
@OnlyIn(Dist.CLIENT)
public class TankWidget extends Widget {

	private int overlayTexX = 176;
	private int overlayTexY = 0;
	private int slot;
	protected boolean drawOverlay = true;

	public TankWidget(WidgetManager manager, int xPos, int yPos, int slot) {
		super(manager, xPos, yPos);
		this.slot = slot;
		this.height = 58;
	}

	public TankWidget setOverlayOrigin(int x, int y) {
		overlayTexX = x;
		overlayTexY = y;
		return this;
	}


	@Nullable
	private AbstractContainerMenu getContainerMenu() {
		return manager.gui.getContainer();
	}


	@Nullable
	public IFluidTank getTank() {
		AbstractContainerMenu container = getContainerMenu();

		if (container instanceof IContainerLiquidTanks liquidTanks) {
			return liquidTanks.getTank(slot);
		} else if (container instanceof ContainerFarm farm) {
			return farm.getTank(slot);
		}

		return null;
	}

	@Override
	public void draw(GuiGraphics graphics, int startX, int startY) {
		IFluidTank tank = getTank();

		if (tank != null && tank.getCapacity() > 0) {
			FluidStack contents = tank.getFluid();

			if (!contents.isEmpty() && contents.getAmount() > 0) {
				Fluid fluid = contents.getFluid();
				IClientFluidTypeExtensions fluidProperties =
						IClientFluidTypeExtensions.of(fluid);

				Fluids fluidDefinition = Fluids.getFluidDefinition(contents);
				int fluidColor = fluidDefinition != null
						? fluidDefinition.getParticleColor().getRGB()
						: fluidProperties.getTintColor(contents);

				int scaledAmount = contents.getAmount() * height / tank.getCapacity();
				scaledAmount = Math.max(1, Math.min(height, scaledAmount));

				int x = startX + xPos;
				int y = startY + yPos + height - scaledAmount;

				if (fluid == net.minecraft.world.level.material.Fluids.LAVA) {
					// Use the block-atlas sprite so vanilla lava keeps its animated texture.
					TextureAtlasSprite lavaSprite = Minecraft.getInstance()
							.getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
							.apply(fluidProperties.getStillTexture(contents));
					graphics.blit(
							x,
							y,
							0,
							width,
							scaledAmount,
							lavaSprite
						);
				} else {
					// Forestry FluidTypes currently use a solid tint because they
					// do not provide still-texture locations.
					graphics.fill(
							x,
							y,
							x + width,
							y + scaledAmount,
							fluidColor
					);
				}
				graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
				}
			}
		

		if (drawOverlay) {
			graphics.blit(
					manager.gui.textureFile,
					startX + xPos,
					startY + yPos,
					overlayTexX,
					overlayTexY,
					16,
					60
					);
		}
	}

	@Override
	public ToolTip getToolTip(int mouseX, int mouseY) {
		IFluidTank tank = getTank();

		if (tank instanceof StandardTank standardTank) {
			return standardTank.getToolTip();
		}

		return null;
	}


	@Override
	public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
		Player player = manager.minecraft.player;

		if (player == null) {
			return;
		}

		ItemStack itemStack = player.containerMenu.getCarried();
		if (itemStack.isEmpty()) {
			return;
		}

		Item held = itemStack.getItem();
		AbstractContainerMenu container = getContainerMenu();

		if (held instanceof IToolPipette
				&& container instanceof IContainerLiquidTanks liquidTanks) {
			liquidTanks.handlePipetteClickClient(slot, player);
		}
	}

}

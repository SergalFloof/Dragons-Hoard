
package dragonshoard.core.client.render.fluid;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import dragonshoard.arboretum.core.fluids.Fluids;

public final class FluidGuiRenderer {
    private FluidGuiRenderer() {
    }

    public static void drawFluid(
            GuiGraphics graphics,
            FluidStack fluid,
            double startX,
            double startY,
            double endX,
            double endY
    ) {
        if (fluid == null || fluid.isEmpty()) {
            return;
        }

        // Forestry's legacy fluid textures are not neutral tint masks.
        // Render registered Forestry fluids using their defined liquid color
        // instead of multiplying that color into the pre-colored texture.
        Fluids forestryFluid = Fluids.getFluidDefinition(fluid);
        if (forestryFluid != null) {
            int color = forestryFluid.getParticleColor().getRGB();
            graphics.fill(
                    (int) Math.min(startX, endX),
                    (int) Math.min(startY, endY),
                    (int) Math.max(startX, endX),
                    (int) Math.max(startY, endY),
                    color
            );
            return;
        }

        IClientFluidTypeExtensions extensions =
                IClientFluidTypeExtensions.of(fluid.getFluid());

        var texture = extensions.getStillTexture(fluid);
        if (texture == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        TextureAtlas atlas = minecraft.getModelManager()
                .getAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite sprite = atlas.getSprite(texture);

        int tint = extensions.getTintColor(fluid);
        float red = ((tint >> 16) & 0xFF) / 255.0F;
        float green = ((tint >> 8) & 0xFF) / 255.0F;
        float blue = (tint & 0xFF) / 255.0F;
        float alpha = ((tint >> 24) & 0xFF) / 255.0F;

        if (alpha == 0.0F) {
            alpha = 1.0F;
        }

        RenderSystem.setShaderColor(
                red, green, blue, alpha
        );

        double width = Math.abs(endX - startX);
        double height = Math.abs(endY - startY);
        int directionX = endX >= startX ? 1 : -1;
        int directionY = endY >= startY ? 1 : -1;

        double x = startX;
        while (Math.abs(x - startX) < width) {
            int tileWidth = (int) Math.min(16.0, width - Math.abs(x - startX));

            double y = startY;
            while (Math.abs(y - startY) < height) {
                int tileHeight = (int) Math.min(16.0, height - Math.abs(y - startY));

                int drawX = (int) Math.round(x);
                int drawY = (int) Math.round(y);

                graphics.blit(
                        drawX,
                        drawY,
                        0,
                        tileWidth,
                        tileHeight,
                        sprite,
                        0.0F,
                        0.0F,
                        tileWidth / 16.0F,
                        tileHeight / 16.0F
                );

                y += directionY * tileHeight;
            }

            x += directionX * tileWidth;
        }

        RenderSystem.setShaderColor(
                1.0F, 1.0F, 1.0F, 1.0F
        );
    }
}

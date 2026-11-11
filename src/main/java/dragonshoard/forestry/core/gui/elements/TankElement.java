
package dragonshoard.forestry.core.gui.elements;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Rarity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import dragonshoard.forestry.core.gui.Drawable;
import dragonshoard.forestry.core.utils.Translator;

@OnlyIn(Dist.CLIENT)
public class TankElement extends GuiElement {
    @Nullable
    private final Drawable background;

    @Nullable
    private final Drawable overlay;

    private final Supplier<IFluidHandler> tank;

    public TankElement(
            int xPos,
            int yPos,
            @Nullable Drawable background,
            Supplier<IFluidHandler> tank) {
        this(xPos, yPos, background, tank, null);
    }

    public TankElement(
            int xPos,
            int yPos,
            @Nullable Drawable background,
            Supplier<IFluidHandler> tank,
            @Nullable Drawable overlay) {
        this(xPos, yPos, background, tank, overlay, 16, 58);
    }

    public TankElement(
            int xPos,
            int yPos,
            @Nullable Drawable background,
            Supplier<IFluidHandler> tank,
            @Nullable Drawable overlay,
            int width,
            int height) {
        super(xPos, yPos, width, height);
        this.background = background;
        this.tank = tank;
        this.overlay = overlay;
    }

    @Nullable
    private FluidStack getFluid() {
        IFluidHandler handler = tank.get();
        if (handler == null || handler.getTanks() == 0) {
            return null;
        }
        return handler.getFluidInTank(0);
    }

    @Override
    public void drawElement(int mouseX, int mouseY) {
        // Rendering is handled by the GuiGraphics overload.
    }

    @Override
    public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
        if (background != null) {
            background.draw(graphics, 0, 0);
        }

        IFluidHandler handler = tank.get();
        if (handler != null && handler.getTanks() > 0) {
            FluidStack contents = handler.getFluidInTank(0);
            int capacity = handler.getTankCapacity(0);

            if (!contents.isEmpty() && capacity > 0) {
                int scaledAmount = (int) ((long) contents.getAmount() * height / capacity);
                scaledAmount = Math.min(height, Math.max(1, scaledAmount));

                ResourceLocation fluidId =
                        BuiltInRegistries.FLUID.getKey(contents.getFluid());

                TextureAtlasSprite sprite = Minecraft.getInstance()
                        .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                        .apply(fluidId);

                int color = 0xFFFFFFFF;

                graphics.pose().pushPose();
                graphics.setColor(
                        ((color >> 16) & 0xFF) / 255.0F,
                        ((color >> 8) & 0xFF) / 255.0F,
                        (color & 0xFF) / 255.0F,
                        1.0F);

                int xTileCount = width / 16;
                int xRemainder = width % 16;
                int yTileCount = scaledAmount / 16;
                int yRemainder = scaledAmount % 16;

                for (int xTile = 0; xTile <= xTileCount; xTile++) {
                    for (int yTile = 0; yTile <= yTileCount; yTile++) {
                        int tileWidth = xTile == xTileCount ? xRemainder : 16;
                        int tileHeight = yTile == yTileCount ? yRemainder : 16;

                        if (tileWidth <= 0 || tileHeight <= 0) {
                            continue;
                        }

                        int x = xTile * 16;
                        int y = height - (yTile + 1) * 16;

                        int maskTop = 16 - tileHeight;
                        int maskRight = 16 - tileWidth;

                        float u0 = sprite.getU0();
                        float u1 = sprite.getU1() -
                                maskRight / 16.0F * (sprite.getU1() - sprite.getU0());
                        float v0 = sprite.getV0();
                        float v1 = sprite.getV1() -
                                maskTop / 16.0F * (sprite.getV1() - sprite.getV0());


                        graphics.blit(
                        		x,
                        		y + maskTop,
                        		0,
                        		tileWidth,
                        		tileHeight,
                        		sprite
                        		);

                    }
                }

                graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                graphics.pose().popPose();
            }
        }

        if (overlay != null) {
            overlay.draw(graphics, 0, 0);
        }
    }

    @Override
    public List<String> getTooltip(int mouseX, int mouseY) {
        IFluidHandler handler = tank.get();
        if (handler == null || handler.getTanks() == 0) {
            return Collections.emptyList();
        }

        FluidStack fluidStack = handler.getFluidInTank(0);
        int capacity = handler.getTankCapacity(0);
        int amount = fluidStack.isEmpty() ? 0 : fluidStack.getAmount();

        List<String> tooltip = new ArrayList<>();

        if (!fluidStack.isEmpty()) {
        	Rarity rarity = Rarity.COMMON;
            MutableComponent name = fluidStack.getDisplayName().copy();

            if (rarity.color != null) {
                name.withStyle(style -> style.withColor(rarity.color));
            }

            tooltip.add(name.getString());
        }

        tooltip.add(Translator.translateToLocalFormatted(
                "for.gui.tooltip.liquid.amount",
                amount,
                capacity));

        return tooltip;
    }

    @Override
    public boolean hasTooltip() {
        return true;
    }
}

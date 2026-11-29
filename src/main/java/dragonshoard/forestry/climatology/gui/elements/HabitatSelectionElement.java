
package dragonshoard.forestry.climatology.gui.elements;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.core.registries.Registries;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.api.climate.IClimateTransformer;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.gui.events.GuiEvent;
import dragonshoard.forestry.climatology.gui.GuiHabitatFormer;
import dragonshoard.forestry.core.climate.ClimateStateHelper;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.elements.GuiElement;
import dragonshoard.forestry.core.gui.elements.layouts.ElementGroup;
import dragonshoard.forestry.core.utils.StringUtil;

@OnlyIn(Dist.CLIENT)
public class HabitatSelectionElement extends ElementGroup {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Constants.ASSETS, "textures/gui/habitat_former.png");

    private static final Comparator<ClimateButton> BUTTON_COMPARATOR =
            Comparator.comparingDouble(ClimateButton::getComparingCode);

    private final List<ClimateButton> buttons = new ArrayList<>();
    private final IClimateTransformer transformer;

    public HabitatSelectionElement(
            int xPos,
            int yPos,
            IClimateTransformer transformer) {

        super(xPos, yPos, 60, 40);

        this.transformer = transformer;

        int x = 0;
        int y = 0;

        for (EnumClimate climate : EnumClimate.values()) {
            ClimateButton button = new ClimateButton(
                    climate,
                    x * 20,
                    y * 20
            );

            buttons.add(button);
            add(button);

            x++;

            if (x >= 3) {
                y++;
                x = 0;
            }
        }
    }

    @Override
    public void drawElement(
            GuiGraphics graphics,
            int mouseX,
            int mouseY) {

        super.drawElement(graphics, mouseX, mouseY);

        ClimateButton button = buttons.stream()
                .min(BUTTON_COMPARATOR)
                .orElse(null);

        if (button == null) {
            return;
        }

        graphics.blit(
                TEXTURE,
                button.getX() - 1,
                button.getY() - 1,
                0,
                233,
                22,
                22
        );
    }

    private enum EnumClimate {
        ICY("habitats/snow", Biomes.SNOWY_PLAINS),
        COLD("habitats/taiga", Biomes.TAIGA),
        HILLS("habitats/hills", Biomes.SWAMP),
        NORMAL("habitats/plains", Biomes.PLAINS),
        WARM("habitats/jungle", Biomes.JUNGLE),
        HOT("habitats/desert", Biomes.DESERT);

        private final IClimateState climateState;
        private final String spriteName;

        EnumClimate(String spriteName, net.minecraft.resources.ResourceKey<Biome> biomeKey) {
        	Biome biome = net.minecraft.core.RegistryAccess
        	        .fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)
        	        .registryOrThrow(Registries.BIOME)
        	        .getHolderOrThrow(biomeKey)
        	        .value();

            climateState = ClimateStateHelper.of(
                    biome.getBaseTemperature(),
                    biome.getModifiedClimateSettings().downfall()
            );

            this.spriteName = spriteName;
        }

        public TextureAtlasSprite getSprite() {
            return ForestryAPI.textureManager.getDefault(spriteName);
        }
    }

    private class ClimateButton extends GuiElement {

        private final EnumClimate climate;

        private ClimateButton(EnumClimate climate, int xPos, int yPos) {
            super(xPos, yPos, 20, 20);

            this.climate = climate;

            addSelfEventHandler(GuiEvent.DownEvent.class, event -> {
                IClimateState climateState = climate.climateState;

                GuiHabitatFormer former =
                        (GuiHabitatFormer) getWindow().getGui();

                former.setClimate(climateState);
                former.sendClimateUpdate();
            });

            addTooltip((tooltip, element, mouseX, mouseY) -> {
                tooltip.add(
                        "T: " + StringUtil.floatAsPercent(
                                climate.climateState.getTemperature()
                        )
                );

                tooltip.add(
                        "H: " + StringUtil.floatAsPercent(
                                climate.climateState.getHumidity()
                        )
                );
            });
        }

        @Override
        public void drawElement(
                GuiGraphics graphics,
                int mouseX,
                int mouseY) {

            graphics.blit(
                    TEXTURE,
                    0,
                    0,
                    204,
                    46,
                    20,
                    20
            );

            TextureAtlasSprite sprite = climate.getSprite();

            graphics.blit(
                    2,
                    2,
                    0,
                    16,
                    16,
                    sprite
            );
        }

        private double getComparingCode() {
            IClimateState target = transformer.getTarget();
            IClimateState state = climate.climateState;

            double temp = target.getTemperature() - state.getTemperature();
            double hem = target.getHumidity() - state.getHumidity();

            return Math.abs(temp + hem);
        }
    }
}

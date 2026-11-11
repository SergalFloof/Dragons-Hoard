
package dragonshoard.forestry.climatology.gui.elements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.climate.ClimateType;
import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.api.climate.IClimateTransformer;
import dragonshoard.forestry.api.gui.events.GuiEvent;
import dragonshoard.forestry.climatology.gui.GuiHabitatFormer;
import dragonshoard.forestry.core.gui.elements.GuiElement;
import dragonshoard.forestry.core.utils.StringUtil;
import dragonshoard.forestry.core.utils.Translator;

@OnlyIn(Dist.CLIENT)
public class ClimateBarElement extends GuiElement {

    public static final float MAX_VALUE = 2.0F;

    private final IClimateTransformer transformer;
    private final ClimateType type;

    private boolean dragging;

    public ClimateBarElement(
            int xPos,
            int yPos,
            IClimateTransformer transformer,
            ClimateType type) {

        super(xPos, yPos, 52, 12);

        this.transformer = transformer;
        this.type = type;

        addSelfEventHandler(GuiEvent.DownEvent.class, event -> {
            if (Screen.hasControlDown()) {
                GuiHabitatFormer former =
                        (GuiHabitatFormer) getWindow().getGui();

                IClimateState climateState = former.getClimate();

                IClimateState newState = climateState.toImmutable()
                        .setClimate(
                                type,
                                transformer.getDefault().getTemperature()
                        );

                former.setClimate(newState);
                former.sendClimateUpdate();
                return;
            }

            dragging = true;
            handleMouse(event.getRelativeX(), event.getRelativeY());
        });

        addSelfEventHandler(GuiEvent.UpEvent.class, event -> {
            if (dragging) {
                dragging = false;

                GuiHabitatFormer former =
                        (GuiHabitatFormer) getWindow().getGui();

                former.sendClimateUpdate();
            }
        });

        addTooltip((tooltip, element, mouseX, mouseY) -> {
            IClimateState targetedState = transformer.getTarget();
            IClimateState state = transformer.getCurrent();
            IClimateState defaultState = transformer.getDefault();

            tooltip.add(Translator.translateToLocalFormatted(
                    "for.gui.habitat_former.climate.target",
                    StringUtil.floatAsPercent(targetedState.getClimate(type))
            ));

            tooltip.add(Translator.translateToLocalFormatted(
                    "for.gui.habitat_former.climate.value",
                    StringUtil.floatAsPercent(state.getClimate(type))
            ));

            tooltip.add(Translator.translateToLocalFormatted(
                    "for.gui.habitat_former.climate.default",
                    StringUtil.floatAsPercent(defaultState.getClimate(type))
            ));
        });
    }

    @Override
    public void drawElement(
            GuiGraphics graphics,
            int mouseX,
            int mouseY) {

        handleMouse(mouseX - getX(), mouseY - getY());

        GuiHabitatFormer gui =
                (GuiHabitatFormer) getWindow().getGui();

        int progressScaled = getProgressScaled();

        graphics.setColor(
                type == ClimateType.TEMPERATURE ? 1.0F : 0.498F,
                type == ClimateType.TEMPERATURE ? 0.843F : 0.957F,
                type == ClimateType.TEMPERATURE ? 0.0F : 0.957F,
                1.0F
        );

        graphics.blit(
                GuiHabitatFormer.TEXTURE,
                1, 1,
                177, 69,
                progressScaled, 10
        );

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        graphics.blit(
                GuiHabitatFormer.TEXTURE,
                1 + getDefaultPosition(), 1,
                232 + (type == ClimateType.TEMPERATURE ? 3 : 0), 69,
                1, 10
        );

        graphics.blit(
                GuiHabitatFormer.TEXTURE,
                1 + getPointerPosition(), 1,
                229, 69,
                1, 10
        );

        graphics.blit(
                GuiHabitatFormer.TEXTURE,
                1, 1,
                177, 80,
                50, 10
        );
    }

    private int getProgressScaled() {
        float value = transformer.getCurrent().getClimate(type);

        return (int) (value * (width - 2) / MAX_VALUE);
    }

    private int getPointerPosition() {
        float targetedValue = transformer.getTarget().getClimate(type);

        return (int) (targetedValue * 49 / MAX_VALUE);
    }

    private int getDefaultPosition() {
        float value = transformer.getDefault().getClimate(type);

        return (int) (value * 49 / MAX_VALUE);
    }

    private void handleMouse(int mouseX, int mouseY) {
        if (!dragging) {
            return;
        }

        if (mouseX < 1
                || mouseY < 1
                || mouseX > width - 1
                || mouseY > height - 1) {
            return;
        }

        float quotient = Mth.clamp(
                (mouseX - 1) / (float) (width - 3),
                0.0F,
                1.0F
        );

        float value = MAX_VALUE * quotient;

        GuiHabitatFormer former =
                (GuiHabitatFormer) getWindow().getGui();

        IClimateState climateState = former.getClimate();

        IClimateState newState = climateState.toImmutable()
                .setClimate(type, value);

        former.setClimate(newState);
    }
}

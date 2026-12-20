
package dragonshoard.arboretum.climatology.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.climate.ClimateType;
import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.api.climate.IClimateTransformer;
import dragonshoard.arboretum.api.gui.GuiElementAlignment;
import dragonshoard.arboretum.api.gui.events.ElementEvent;
import dragonshoard.arboretum.climatology.gui.elements.ClimateBarElement;
import dragonshoard.arboretum.climatology.gui.elements.HabitatSelectionElement;
import dragonshoard.arboretum.climatology.gui.elements.SpeciesSelectionElement;
import dragonshoard.arboretum.climatology.network.packets.PacketSelectClimateTargeted;
import dragonshoard.arboretum.climatology.tiles.TileHabitatFormer;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.gui.elements.ButtonElement;
import dragonshoard.arboretum.core.gui.elements.ScrollBarElement;
import dragonshoard.arboretum.core.gui.elements.TextEditElement;
import dragonshoard.arboretum.core.gui.elements.layouts.ElementGroup;
import dragonshoard.arboretum.core.gui.widgets.IScrollable;
import dragonshoard.arboretum.core.gui.widgets.TankWidget;
import dragonshoard.arboretum.core.network.packets.PacketGuiSelectRequest;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.client.gui.Drawable;
import dragonshoard.core.util.Translator;

@OnlyIn(Dist.CLIENT)
public class GuiHabitatFormer
        extends GuiForestryTitled<ContainerHabitatFormer>
        implements IScrollable {

    public static final ResourceLocation TEXTURE =
            new ResourceLocation(
                    Constants.ASSETS,
                    "textures/gui/habitat_former.png"
            );

    private static final Drawable TEMPERATURE_FIELD =
            new Drawable(TEXTURE, 204, 22, 52, 12);

    private static final Drawable HUMIDITY_FIELD =
            new Drawable(TEXTURE, 204, 34, 52, 12);

    private static final Drawable SCROLLBAR_SLIDER =
            new Drawable(TEXTURE, 176, 92, 12, 15);

    private static final Drawable CIRCLE_ENABLED_BUTTON =
            new Drawable(TEXTURE, 238, 110, 18, 18);

    private static final Drawable CIRCLE_DISABLED_BUTTON =
            new Drawable(TEXTURE, 220, 110, 18, 18);

    private final TileHabitatFormer tile;
    private final IClimateTransformer transformer;
    private final ElementGroup selectionPage;
    private final ScrollBarElement rangeBar;

    private TextEditElement temperatureEdit;
    private TextEditElement humidityEdit;

    public GuiHabitatFormer(Player player, TileHabitatFormer tile) {
    	super(
    	        Constants.TEXTURE_PATH_GUI + "/habitat_former.png",
    	        new ContainerHabitatFormer(0, player, tile),
    	        player.getInventory(),
    	        Component.empty(),
    	        tile
    	);

        this.transformer = tile.getTransformer();
        this.tile = tile;

        this.imageHeight = 233;

        widgetManager.add(new TankWidget(widgetManager, 152, 17, 0));

        window.add(new ClimateBarElement(
                61, 33, transformer, ClimateType.TEMPERATURE
        ));

        window.add(new ClimateBarElement(
                61, 57, transformer, ClimateType.HUMIDITY
        ));

        rangeBar = window.add(
                new ScrollBarElement(
                        10, 17, 12, 58, SCROLLBAR_SLIDER
                )
        ).setParameters(this, 1, 16, 1);

        rangeBar.addTooltip((tooltip, element, mouseX, mouseY) -> {
            tooltip.add(Translator.translateToLocal(
                    "for.gui.habitat_former.climate.range"
            ));

            tooltip.add(
                    ChatFormatting.GRAY
                            + Translator.translateToLocalFormatted(
                                    "for.gui.habitat_former.climate.range.blocks",
                                    rangeBar.getValue()
                            )
            );
        });

        window.add(new CircleButton(30, 37));

        selectionPage = window.pane(8, 86, 164, 56);

        selectionPage.add(
                new SpeciesSelectionElement(135, 22, transformer)
        );

        selectionPage.label(
                Translator.translateToLocal(
                        "for.gui.habitat_former.climate.habitats"
                ),
                GuiElementAlignment.TOP_CENTER
        ).setLocation(17, 3);

        selectionPage.add(
                new HabitatSelectionElement(67, 12, transformer)
        );

        selectionPage.label(
                Translator.translateToLocal(
                        "for.gui.habitat_former.climate.temperature"
                ),
                GuiElementAlignment.TOP_CENTER
        ).setLocation(-49, 5);

        selectionPage.drawable(7, 15, TEMPERATURE_FIELD);

        temperatureEdit = selectionPage.add(
                new TextEditElement(9, 17, 50, 10)
                        .setMaxLength(3)
        );

        temperatureEdit.addSelfEventHandler(
                ElementEvent.LoseFocus.class,
                event -> setClimate(
                        ClimateType.TEMPERATURE,
                        temperatureEdit.getValue()
                )
        );

        selectionPage.drawable(7, 39, HUMIDITY_FIELD);

        selectionPage.label(
                Translator.translateToLocal(
                        "for.gui.habitat_former.climate.humidity"
                ),
                GuiElementAlignment.TOP_CENTER
        ).setLocation(-49, 30);

        humidityEdit = selectionPage.add(
                new TextEditElement(9, 41, 50, 10)
                        .setMaxLength(3)
        );

        humidityEdit.addSelfEventHandler(
                ElementEvent.LoseFocus.class,
                event -> setClimate(
                        ClimateType.HUMIDITY,
                        humidityEdit.getValue()
                )
        );
    }

    @Override
    public void containerTick() {
        super.containerTick();

        IClimateState target = transformer.getTarget();

        if (humidityEdit != null && !window.isFocused(humidityEdit)) {
            humidityEdit.setValue(Integer.toString(
                    (int) (Mth.clamp(
                            target.getHumidity(),
                            0.0F,
                            2.0F
                    ) * 100)
            ));
        }

        if (temperatureEdit != null && !window.isFocused(temperatureEdit)) {
            temperatureEdit.setValue(Integer.toString(
                    (int) (Mth.clamp(
                            target.getTemperature(),
                            0.0F,
                            2.0F
                    ) * 100)
            ));
        }

        if (rangeBar.getValue() != transformer.getRange()) {
            updateRange();
        }
    }

    private void updateRange() {
        rangeBar.setValue(transformer.getRange());
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY) {

        super.renderBg(graphics, partialTick, mouseX, mouseY);

        drawCenteredString(
                graphics,
                Translator.translateToLocal(
                        "for.gui.habitat_former.climate.temperature"
                ),
                imageWidth / 2,
                23
        );

        drawCenteredString(
                graphics,
                Translator.translateToLocal(
                        "for.gui.habitat_former.climate.humidity"
                ),
                imageWidth / 2,
                47
        );
    }

    private void drawCenteredString(
            GuiGraphics graphics,
            String text,
            int x,
            int y) {

        graphics.drawString(
                font,
                text,
                leftPos + x - font.width(text) / 2,
                topPos + y,
                0xFFFFFF,
                true
        );
    }

    public void setClimate(ClimateType type, String text) {
        int value;

        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException exception) {
            value = 0;
        }

        float climateValue = Mth.clamp(
                value / 100.0F,
                0.0F,
                2.0F
        );

        IClimateState target = transformer.getTarget();

        setClimate(target.setClimate(type, climateValue));
        sendClimateUpdate();
    }

    public void setClimate(IClimateState state) {
        transformer.setTarget(state.copy());
    }

    public void sendClimateUpdate() {
        IClimateState targetedState = transformer.getTarget();

        if (targetedState.isPresent()) {
            BlockPos pos = tile.getBlockPos();

            NetworkUtil.sendToServer(
                    new PacketSelectClimateTargeted(pos, targetedState)
            );
        }
    }

    public IClimateState getClimate() {
        return transformer.getTarget();
    }

    @Override
    protected void addLedgers() {
        addClimateLedger(tile);
        addErrorLedger(tile);
        addPowerLedger(tile.getEnergyManager());
        addHintLedger("habitat_former");
    }

    @Override
    public void onScroll(int value) {
        NetworkUtil.sendToServer(
                new PacketGuiSelectRequest(
                        ContainerHabitatFormer.REQUEST_ID_RANGE,
                        value
                )
        );

        transformer.setRange(value);
    }

    @Override
    public boolean isFocused(int mouseX, int mouseY) {
        return rangeBar.isMouseOver();
    }

    private class CircleButton extends ButtonElement {

        private CircleButton(int xPos, int yPos) {
            super(
                    xPos,
                    yPos,
                    18,
                    18,
                    CIRCLE_DISABLED_BUTTON,
                    CIRCLE_ENABLED_BUTTON,
                    button -> ((CircleButton) button).onButtonPressed()
            );

            addTooltip((tooltip, element, mouseX, mouseY) ->
                    tooltip.add(Translator.translateToLocal(
                            "for.gui.habitat_former.climate.circle."
                                    + (transformer.isCircular()
                                            ? "enabled"
                                            : "disabled")
                    ))
            );
        }

        private void onButtonPressed() {
            transformer.setCircular(!transformer.isCircular());

            NetworkUtil.sendToServer(
                    new PacketGuiSelectRequest(
                            ContainerHabitatFormer.REQUEST_ID_CIRCLE,
                            transformer.isCircular() ? 1 : 0
                    )
            );
        }

        @Override
        protected int getHoverState(boolean mouseOver) {
            return transformer.isCircular() ? 1 : 0;
        }
    }
}

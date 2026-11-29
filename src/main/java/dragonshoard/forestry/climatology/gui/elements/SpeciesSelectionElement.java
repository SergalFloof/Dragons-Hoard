
package dragonshoard.forestry.climatology.gui.elements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.climate.IClimateTransformer;
import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.gui.events.GuiEvent;
import dragonshoard.forestry.core.climate.ClimateStateHelper;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.elements.GuiElement;

@OnlyIn(Dist.CLIENT)
public class SpeciesSelectionElement extends GuiElement {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(
                    Constants.ASSETS,
                    "textures/gui/habitat_former.png"
            );

    public SpeciesSelectionElement(
            int xPos,
            int yPos,
            IClimateTransformer transformer) {

        super(xPos, yPos, 22, 22);

        addSelfEventHandler(GuiEvent.DownEvent.class, event -> {
            Player player = Minecraft.getInstance().player;

            if (player == null) {
                return;
            }

            ItemStack itemStack = player.containerMenu.getCarried();

            if (itemStack.isEmpty()) {
                return;
            }

            IIndividual individual =
                    AlleleManager.alleleRegistry.getIndividual(itemStack);

            if (individual == null) {
                return;
            }

            IAlleleSpecies primary = individual.getGenome().getPrimary();

            EnumTemperature temperature = primary.getTemperature();
            EnumHumidity humidity = primary.getHumidity();

            float temp;
            float humid;

            switch (temperature) {
                case HELLISH:
                    temp = 2.0F;
                    break;
                case HOT:
                    temp = 1.25F;
                    break;
                case WARM:
                    temp = 0.9F;
                    break;
                case COLD:
                    temp = 0.15F;
                    break;
                case ICY:
                    temp = 0.0F;
                    break;
                case NORMAL:
                default:
                    temp = 0.79F;
                    break;
            }

            switch (humidity) {
                case DAMP:
                    humid = 0.9F;
                    break;
                case ARID:
                    humid = 0.2F;
                    break;
                case NORMAL:
                default:
                    humid = 0.4F;
                    break;
            }

            transformer.setTarget(
                    ClimateStateHelper.INSTANCE.create(temp, humid)
            );
        });
    }

    @Override
    public void drawElement(
            GuiGraphics graphics,
            int mouseX,
            int mouseY) {

        super.drawElement(graphics, mouseX, mouseY);

        graphics.blit(
                TEXTURE,
                0,
                0,
                224,
                46,
                22,
                22
        );
    }

    @Override
    public boolean canMouseOver() {
        return true;
    }
}

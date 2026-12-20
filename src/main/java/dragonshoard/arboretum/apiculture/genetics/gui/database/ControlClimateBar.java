
package dragonshoard.arboretum.apiculture.genetics.gui.database;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlClimateBar extends Control implements ITooltip {

    private static final int[] TEMP_COLORS = {
            0x00fffb,
            0x78bbff,
            0x4fff30,
            0xffff00,
            0xffa200,
            0xff0000
    };

    private static final int[] HUMID_COLORS = {
            0xffe7a3,
            0x1aff00,
            0x307cff
    };

    private final boolean isHumidity;
    private final List<Integer> tolerated;

    public ControlClimateBar(
            IWidget parent,
            int x,
            int y,
            int width,
            int height
    ) {
        this(parent, x, y, width, height, false);
    }

    public ControlClimateBar(
            IWidget parent,
            int x,
            int y,
            int width,
            int height,
            boolean humidity
    ) {
        super(parent, x, y, width, height);

        tolerated = new ArrayList<>();
        addAttribute(Attribute.MOUSE_OVER);

        isHumidity = humidity;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            Tooltip tooltip,
            TooltipFlag tooltipFlag
    ) {
        if (tolerated.isEmpty()) {
            return;
        }

        int types = isHumidity ? 3 : 6;

        float segmentWidth = (getSize().xPos() - 2.0F) / types;

        if (segmentWidth <= 0.0F) {
            return;
        }

        int type = (int) (
                (getRelativeMousePosition().xPos() - 1.0F)
                        / segmentWidth
        );

        if (type < 0 || type >= types || !tolerated.contains(type)) {
            return;
        }

        if (isHumidity) {
            tooltip.add(EnumHumidity.values()[type].name);
        } else {
            tooltip.add(EnumTemperature.values()[type + 1].name);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        CraftGUI.RENDER.texture(
                CraftGUITexture.ENERGY_BAR_BACK,
                getArea()
        );

        int types = isHumidity ? 3 : 6;
        int width = (int) ((getSize().xPos() - 2.0F) / types);

        for (int i = 0; i < types; ++i) {
            if (!tolerated.contains(i)) {
                continue;
            }

            int x = i * width;

            int color = isHumidity
                    ? HUMID_COLORS[i]
                    : TEMP_COLORS[i];

            RenderUtil.drawSolidRect(
                    new Area(
                            x + 1,
                            1,
                            width,
                            getSize().yPos() - 2
                    ),
                    color
            );
        }

        CraftGUI.RENDER.texture(
                CraftGUITexture.ENERGY_BAR_GLASS,
                getArea()
        );
    }

    public void setSpecies(IAlleleBeeSpecies species) {
        tolerated.clear();

        if (species == null || BeeManager.beeRoot == null) {
            return;
        }

        IAllele[] template = BeeManager.beeRoot.getTemplate(species);

        IBeeGenome genome =
                BeeManager.beeRoot.templateAsGenome(template);

        int main;
        EnumTolerance tolerance;

        if (!isHumidity) {
            main = species.getTemperature().ordinal() - 1;
            tolerance = genome.getToleranceTemp();
        } else {
            main = species.getHumidity().ordinal();
            tolerance = genome.getToleranceHumid();
        }

        int types = isHumidity ? 3 : 6;

        if (main < 0 || main >= types) {
            return;
        }

        tolerated.add(main);

        int up = 0;
        int down = 0;

        switch (tolerance) {
            case BOTH_5:
                up = 5;
                down = 5;
                break;
            case BOTH_4:
                up = 4;
                down = 4;
                break;
            case BOTH_3:
                up = 3;
                down = 3;
                break;
            case BOTH_2:
                up = 2;
                down = 2;
                break;
            case BOTH_1:
                up = 1;
                down = 1;
                break;

            case UP_5:
                up = 5;
                break;
            case UP_4:
                up = 4;
                break;
            case UP_3:
                up = 3;
                break;
            case UP_2:
                up = 2;
                break;
            case UP_1:
                up = 1;
                break;

            case DOWN_5:
                down = 5;
                break;
            case DOWN_4:
                down = 4;
                break;
            case DOWN_3:
                down = 3;
                break;
            case DOWN_2:
                down = 2;
                break;
            case DOWN_1:
                down = 1;
                break;

            case NONE:
            default:
                break;
        }

        for (int i = 1; i <= up; ++i) {
            if (main + i < types) {
                tolerated.add(main + i);
            }
        }

        for (int i = 1; i <= down; ++i) {
            if (main - i >= 0) {
                tolerated.add(main - i);
            }
        }
    }
}

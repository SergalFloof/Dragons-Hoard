
package dragonshoard.binnie.extratrees.machines.brewery.window;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.resource.textures.StandardTexture;
import dragonshoard.forestry.core.gui.resource.textures.Texture;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.utils.datastructures.ItemStackSet;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlProgressBase;

import dragonshoard.binnie.extratrees.core.ExtraTreeTexture;
import dragonshoard.binnie.extratrees.machines.brewery.BreweryLogic;
import dragonshoard.binnie.extratrees.machines.brewery.recipes.BreweryRecipeManager;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;

import java.util.Collections;

public class ControlBreweryProgress extends ControlProgressBase {

    private static final Texture BREWERY =
            new StandardTexture(0, 69, 34, 39, ExtraTreeTexture.GUI);

    // TODO: Determine whether this overlay is still needed.
    private static final Texture BREWERY_OVERLAY =
            new StandardTexture(34, 69, 34, 39, ExtraTreeTexture.GUI);

    protected ControlBreweryProgress(
            final IWidget parent,
            final int x,
            final int y
    ) {
        super(parent, x, y, 34, 39);
        this.addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        CraftGUI.RENDER.texture(BREWERY, Point.ZERO);

        final BreweryLogic logic = Machine.getInterface(
                BreweryLogic.class,
                Window.get(this).getInventory()
        );

        if (logic == null
                || logic.getCurrentCrafting() == null
                || logic.getCurrentCrafting().getInputFluid() == null) {
            return;
        }

        final FluidStack output = BreweryRecipeManager.getOutput(
                logic.getCurrentCrafting()
        );

        final FluidStack input =
                logic.getCurrentCrafting().getInputFluid();

        final int fermentedHeight = Math.max(
                0,
                Math.min(
                        32,
                        (int) (32.0F * logic.getProgress() / 100.0F)
                )
        );

        final GuiGraphics graphics = RenderUtil.getGuiGraphics();

        if (graphics == null) {
            return;
        }

        // Render the unfermented input fluid.
        final int inputHeight = 32 - fermentedHeight;

        if (inputHeight > 0) {
            CraftGUI.RENDER.limitArea(
                    new Area(
                            new Point(1, 6).add(this.getAbsolutePosition()),
                            new Point(32, inputHeight)
                    ),
                    guiWidth,
                    guiHeight
            );

            RenderUtil.drawFluid(new Point(1, 6), input);
            RenderUtil.drawFluid(new Point(17, 6), input);
            RenderUtil.drawFluid(new Point(1, 22), input);
            RenderUtil.drawFluid(new Point(17, 22), input);

            graphics.disableScissor();
        }

        // Render the fermented output fluid.
        if (fermentedHeight > 0) {
            CraftGUI.RENDER.limitArea(
                    new Area(
                            new Point(
                                    1,
                                    38 - fermentedHeight
                            ).add(this.getAbsolutePosition()),
                            new Point(32, fermentedHeight)
                    ),
                    guiWidth,
                    guiHeight
            );

            RenderUtil.drawFluid(new Point(1, 6), output);
            RenderUtil.drawFluid(new Point(17, 6), output);
            RenderUtil.drawFluid(new Point(1, 22), output);
            RenderUtil.drawFluid(new Point(17, 22), output);

            graphics.disableScissor();
        }

        // Render the recipe ingredients.
        final ItemStackSet stacks = new ItemStackSet();

        Collections.addAll(
                stacks,
                logic.getCurrentCrafting().getInputGrains()
        );

        stacks.add(logic.getCurrentCrafting().getIngredient());

        int x = 1;
        int y = 6;

        for (final ItemStack stack : stacks) {
            RenderUtil.drawItem(new Point(x, y), stack);

            x += 16;

            if (x > 18) {
                x = 1;
                y += 16;
            }
        }
    }
}

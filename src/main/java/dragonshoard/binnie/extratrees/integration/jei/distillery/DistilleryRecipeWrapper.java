package dragonshoard.binnie.extratrees.integration.jei.distillery;

import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.binnie.extratrees.machines.distillery.window.ControlDistilleryProgress;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class DistilleryRecipeWrapper implements IRecipeWrapper {
	private final int level;
	private final FluidStack input;
	private final FluidStack output;

	public DistilleryRecipeWrapper(int level, FluidStack input, FluidStack output) {
		this.level = level;
		this.input = input;
		this.output = output;
	}

	@Override
	public void getIngredients(IIngredients ingredients) {
		ingredients.setInput(FluidStack.class, input);
		ingredients.setOutput(FluidStack.class, output);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void drawInfo(Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {
		CraftGUI.RENDER.texture(ControlDistilleryProgress.OUTPUT, new Point(47, 14 + level * 15));
	}
}

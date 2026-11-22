package dragonshoard.forestry.core.machines.inventory;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.core.render.ForestrySprite;
import dragonshoard.forestry.core.AbstractMod;
import dragonshoard.forestry.core.render.ForestryResourceManager;

import java.util.ArrayList;
import java.util.List;

public class ValidatorSprite {

	private final List<ForestrySprite> spritesInput;
	private final List<ForestrySprite> spritesOutput;

	public ValidatorSprite(final AbstractMod mod, final String pathInput, final String pathOutput) {
		this(mod.getModId(), pathInput, pathOutput);
	}

	public ValidatorSprite(final String modId, final String pathInput, final String pathOutput) {
		this.spritesInput = new ArrayList<>();
		this.spritesOutput = new ArrayList<>();
		this.spritesInput.add(ForestryResourceManager.getInstance().getItemSprite(modId, pathInput));
		this.spritesOutput.add(ForestryResourceManager.getInstance().getItemSprite(modId, pathOutput));
	}

	public ForestrySprite getSprite(final boolean input) {
		return input ? this.spritesInput.get(0) : this.spritesOutput.get(0);
	}
}

package dragonshoard.arboretum.core.machines.inventory;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.core.render.ForestryResourceManager;
import dragonshoard.arboretum.core.render.ForestrySprite;

public class ValidatorSprite {

	private final List<ForestrySprite> spritesInput;
	private final List<ForestrySprite> spritesOutput;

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

package dragonshoard.binnie.core.machines.inventory;

import dragonshoard.binnie.core.AbstractMod;
import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.resource.BinnieSprite;

import java.util.ArrayList;
import java.util.List;

public class ValidatorSprite {

	private final List<BinnieSprite> spritesInput;
	private final List<BinnieSprite> spritesOutput;

	public ValidatorSprite(final AbstractMod mod, final String pathInput, final String pathOutput) {
		this(mod.getModId(), pathInput, pathOutput);
	}

	public ValidatorSprite(final String modId, final String pathInput, final String pathOutput) {
		this.spritesInput = new ArrayList<>();
		this.spritesOutput = new ArrayList<>();
		this.spritesInput.add(dragonshoard.binnie.RESOURCE.getItemSprite(modId, pathInput));
		this.spritesOutput.add(dragonshoard.binnie.RESOURCE.getItemSprite(modId, pathOutput));
	}

	public BinnieSprite getSprite(final boolean input) {
		return input ? this.spritesInput.get(0) : this.spritesOutput.get(0);
	}
}

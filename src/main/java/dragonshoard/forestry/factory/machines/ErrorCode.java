package dragonshoard.forestry.factory.machines;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.errors.MachineErrorCode;
import dragonshoard.forestry.core.machines.errors.EnumErrorType;
import dragonshoard.forestry.core.machines.errors.IErrorStateDefinition;
import dragonshoard.forestry.core.utils.Translator;

import javax.annotation.Nullable;

public enum ErrorCode implements IErrorStateDefinition {
	BREWERY_NO_RECIPE("brewery.no.recipe", MachineErrorCode.NO_RECIPE),
	BREWERY_INSUFFICIENT_INGREDIENTS("brewery.insufficient.ingredients"),
	DISTILLERY_INSUFFICIENT_LIQUID("distillery.insufficient.liquid", MachineErrorCode.INSUFFICIENT_LIQUID),
	FRUITPRESS_NO_FRUIT("press.no.fruit", MachineErrorCode.NO_ITEM),
	LUMBERMILL_INSUFFICIENT_WATER("lumbermill.insufficient.water", MachineErrorCode.INSUFFICIENT_LIQUID),
	LUMBERMILL_NO_WOOD("lumbermill.no.wood", MachineErrorCode.NO_ITEM),
	LUMBERMILL_NO_SPACE_BARK("lumbermill.space.bark", MachineErrorCode.NO_SPACE),
	LUMBERMILL_NO_SPACE_PLANKS("lumbermill.space.planks", MachineErrorCode.NO_SPACE),
	LUMBERMILL_NO_SPACE_SAW_DUST("lumbermill.space.saw_dust", MachineErrorCode.NO_SPACE);

	private final String name;
	@Nullable
	private final IErrorStateDefinition parent;
	@Nullable
	private final EnumErrorType type;

	ErrorCode(String name) {
		this(name, null, EnumErrorType.NONE);
	}

	ErrorCode(String name, IErrorStateDefinition parent) {
		this(name, parent, EnumErrorType.NONE);
	}

	ErrorCode(String name, IErrorStateDefinition parent, EnumErrorType type) {
		this.name = name;
		this.parent = parent;
		this.type = type;
	}

	@Override
	public String getUID() {
	    return Constants.MOD_ID + ':' + name;
	}

	public String getDescription() {
		return Translator.translateToLocal("dragonshoard.forestry.errors." + name + ".desc");
	}

	public String getName() {
		if (parent != null) {
			return parent.getName();
		}
		return Translator.translateToLocal("dragonshoard.forestry.errors." + name + ".name");
	}

	@Override
	@Nullable
	public EnumErrorType getType() {
		if (parent != null) {
			return parent.getType();
		}
		return type;
	}
}

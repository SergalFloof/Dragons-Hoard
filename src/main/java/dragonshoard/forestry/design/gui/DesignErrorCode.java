package dragonshoard.forestry.design.gui;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.errors.CoreErrorCode;
import dragonshoard.forestry.core.machines.errors.EnumErrorType;
import dragonshoard.forestry.core.machines.errors.IErrorStateDefinition;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public enum DesignErrorCode implements IErrorStateDefinition {
	DESIGNER_NO_ADHESIVE("designer.no.adhesive", CoreErrorCode.NO_ITEM);

	private final String name;
	@Nullable
	private final IErrorStateDefinition parent;
	@Nullable
	private final EnumErrorType type;

	DesignErrorCode(String name, IErrorStateDefinition parent) {
		this(name, parent, EnumErrorType.NONE);
	}

	DesignErrorCode(String name, IErrorStateDefinition parent, EnumErrorType type) {
		this.name = name;
		this.parent = parent;
		this.type = type;
	}

	@Override
	public String getUID() {
		return Constants.DESIGN_MOD_ID + ':' + name;
	}

	public String getDescription() {
		return Translator.translateToLocal(new ResourceLocation(Constants.DESIGN_MOD_ID, "errors." + name + ".desc"));
	}

	public String getName() {
		if (parent != null) {
			return parent.getName();
		}
		return Translator.translateToLocal(new ResourceLocation(Constants.DESIGN_MOD_ID, "errors." + name + ".name"));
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

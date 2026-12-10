package dragonshoard.forestry.genetics.machine;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.errors.MachineErrorCode;
import dragonshoard.forestry.core.machines.errors.EnumErrorType;
import dragonshoard.forestry.core.machines.errors.IErrorStateDefinition;
import dragonshoard.forestry.core.utils.Translator;
import javax.annotation.Nullable;

public enum GeneticsErrorCode implements IErrorStateDefinition {
	NO_OWNER("no.owner"),
	NO_INDIVIDUAL("no.individual", MachineErrorCode.NO_ITEM),
	NO_SERUM("no.serum", MachineErrorCode.NO_ITEM),
	INVALID_SERUM("invalid.serum", MachineErrorCode.INVALID_ITEM),
	INVALID_SERUM_MISMATCH("invalid.serum.mismatch", INVALID_SERUM),
	INVALID_SERUM_NO("invalid.serum.no.genes", INVALID_SERUM),
	DEFUNCT_SERUM("defunct.serum", MachineErrorCode.INVALID_ITEM),
	EMPTY_SERUM("empty.serum", MachineErrorCode.INVALID_ITEM),
	NO_ENZYME("no.enzyme", MachineErrorCode.NO_ITEM),
	//Acclimatiser
	ACCLIMATISER_NO_ITEM("acclimatiser.no.item", MachineErrorCode.NO_ITEM),
	ACCLIMATISER_CAN_NOT_WORK(".acclimatiser.can.not.acclimatise", MachineErrorCode.INVALID_ITEM),
	//Analyser
	ANALYSER_NO_ITEM("analyser.no.item", MachineErrorCode.NO_ITEM),
	ANALYSER_ALREADY_ANALYSED("analyser.already.analysed", EnumErrorType.ITEM),
	ANALYSER_INSUFFICIENT_DYE("analyser.insufficient.dye", EnumErrorType.ITEM),
	//Genepool
	GENEPOOL_INSUFFICIENT_ETHANOL("genepool.insufficient.ethanol", MachineErrorCode.INSUFFICIENT_LIQUID),
	GENEPOOL_INSUFFICIENT_ENZYME("genepool.insufficient.enzyme", MachineErrorCode.NO_ITEM),
	//Incubator
	INCUBATOR_INSUFFICIENT_LIQUID("incubator.insufficient.liquid", MachineErrorCode.INSUFFICIENT_LIQUID),
	//Inoculator
	INOCULATOR_INSUFFICIENT_VECTOR("insufficient.vector", MachineErrorCode.INSUFFICIENT_LIQUID),
	//Isolator
	ISOLATOR_INSUFFICIENT_ETHANOL("isolator.insufficient.ethanol", MachineErrorCode.INSUFFICIENT_LIQUID),
	ISOLATOR_NO_ROOM("isolator.no.room", MachineErrorCode.NO_SPACE),
	ISOLATOR_NO_EMPTY_SEQUENCER("isolator.no.empty.sequencer", MachineErrorCode.NO_ITEM),
	//Polymeriser
	POLYMERISER_NO_ITEM("polymeriser.no.item", MachineErrorCode.NO_ITEM),
	POLYMERISER_ITEM_FILLED("polymeriser.item.filled", MachineErrorCode.INVALID_ITEM),
	POLYMERISER_INSUFFICIENT_DNA("polymeriser.insufficient.dna", MachineErrorCode.INSUFFICIENT_LIQUID),
	POLYMERISER_INSUFFICIENT_BACTERIA("polymeriser.insufficient.bacteria", MachineErrorCode.INSUFFICIENT_LIQUID),
	//Sequencer
	SEQUENCER_INSUFFICIENT_DYE("sequencer.insufficient.dye", MachineErrorCode.NO_ITEM),
	SEQUENCER_NO_SPACE("sequencer.no.space", MachineErrorCode.NO_SPACE),
	SEQUENCER_NO_DNA("sequencer.no.dna", MachineErrorCode.NO_ITEM);

	private final String name;
	@Nullable
	private final IErrorStateDefinition parent;
	@Nullable
	private final EnumErrorType type;

	GeneticsErrorCode(String name) {
		this(name, null, EnumErrorType.NONE);
	}

	GeneticsErrorCode(String name, EnumErrorType type) {
		this(name, null, type);
	}

	GeneticsErrorCode(String name, IErrorStateDefinition parent) {
		this(name, parent, EnumErrorType.NONE);
	}

	GeneticsErrorCode(String name, IErrorStateDefinition parent, EnumErrorType type) {
		this.name = name;
		this.parent = parent;
		this.type = type;
	}

	@Override
	public String getUID() {
	    return Constants.MOD_ID + ':' + name;
	}

	public String getDescription() {
		return Translator.translateToLocal("genetics.errors." + name + ".desc");
	}

	public String getName() {
		if (parent != null) {
			return parent.getName();
		}
		return Translator.translateToLocal("genetics.errors." + name + ".name");
	}

	@Override
	public EnumErrorType getType() {
		if (parent != null) {
			return parent.getType();
		}
		return type;
	}
}

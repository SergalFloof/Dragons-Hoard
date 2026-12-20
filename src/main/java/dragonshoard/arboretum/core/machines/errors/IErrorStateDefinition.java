package dragonshoard.arboretum.core.machines.errors;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.machines.inventory.Validator;
import dragonshoard.core.util.Translator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public interface IErrorStateDefinition {
	String getDescription();

	/**
	 * Called on errors that point to slots with validators.
	 */
	default String getDescription(Collection<Validator<?>> validators) {
		List<String> validatorStrings = new ArrayList<>();
		for (Validator<?> validator : validators) {
			String validatorString = validator.getTooltip();
			if (!validatorStrings.contains(validatorString)) {
				validatorStrings.add(validatorString);
			}
		}
		if (validatorStrings.size() == 0) {
			return getDescription();
		} else {
			final String validationString;
			if (validatorStrings.size() == 1) {
				validationString = validatorStrings.get(0);
			} else {
				validationString = validatorStrings.toString();
			}
			return Translator.translateToLocalFormatted(
					Constants.ARBORETUM_LANG_PREFIX + ".errors.missing.validated.slot.desc",
			        validationString
			);
		}
	}

	String getName();

	String getUID();

	EnumErrorType getType();
}

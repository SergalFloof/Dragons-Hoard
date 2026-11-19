package dragonshoard.binnie.core.triggers;

import dragonshoard.binnie.core.IInitializable;
import buildcraft.api.statements.StatementManager;

public class ModuleTrigger implements IInitializable {

	@Override
	public void init() {
		BinnieAction.actionPauseProcess = new BinnieAction("Pause Process", "dragonshoard.binnie.action.pauseProcess", "actions/PauseProcess");
		BinnieAction.actionCancelTask = new BinnieAction("Cancel Task", "dragonshoard.binnie.action.cancelTask", "actions/CancelTask");
		StatementManager.registerActionProvider(new ActionProvider());
		//BinnieTrigger.triggerNoBlankTemplate = new BinnieTrigger("No Blank Template", "dragonshoard.binnie.trigger.noBlankTemplate", ExtraBees.instance, "triggers/NoBlankTemplate");
		//BinnieTrigger.triggerNoTemplate = new BinnieTrigger("No Template", "dragonshoard.binnie.trigger.noTemplate", ExtraBees.instance, "triggers/NoTemplate");
		BinnieTrigger.triggerIsWorking = new BinnieTrigger("Is Working", "dragonshoard.binnie.trigger.isWorking", "triggers/IsWorking");
		BinnieTrigger.triggerIsNotWorking = new BinnieTrigger("Is Not Working", "dragonshoard.binnie.trigger.isNotWorking", "triggers/IsNotWorking");
		BinnieTrigger.triggerCanWork = new BinnieTrigger("Can Work", "dragonshoard.binnie.trigger.canWork", "triggers/CanWork");
		BinnieTrigger.triggerCannotWork = new BinnieTrigger("Cannot Work", "dragonshoard.binnie.trigger.cannotWork", "triggers/CannotWork");
		BinnieTrigger.triggerPowerNone = new BinnieTrigger("Power None", "dragonshoard.binnie.trigger.powerNone", "triggers/PowerNone");
		BinnieTrigger.triggerPowerLow = new BinnieTrigger("Power Low", "dragonshoard.binnie.trigger.powerLow", "triggers/PowerLow");
		BinnieTrigger.triggerPowerMedium = new BinnieTrigger("Power Medium", "dragonshoard.binnie.trigger.powerMedium", "triggers/PowerMedium");
		BinnieTrigger.triggerPowerHigh = new BinnieTrigger("Power High", "dragonshoard.binnie.trigger.powerHigh", "triggers/PowerHigh");
		BinnieTrigger.triggerPowerFull = new BinnieTrigger("Power Full", "dragonshoard.binnie.trigger.powerFull", "triggers/PowerFull");
		//BinnieTrigger.triggerSerumFull = new BinnieTrigger("Serum Full", "dragonshoard.binnie.trigger.serumFull", ExtraBees.instance, "triggers/SerumFull");
		//BinnieTrigger.triggerSerumPure = new BinnieTrigger("Serum Pure", "dragonshoard.binnie.trigger.serumPure", ExtraBees.instance, "triggers/SerumPure");
		//BinnieTrigger.triggerSerumEmpty = new BinnieTrigger("Serum Pure", "dragonshoard.binnie.trigger.serumEmpty", ExtraBees.instance, "triggers/SerumEmpty");
		StatementManager.registerTriggerProvider(new TriggerProvider());
	}
}

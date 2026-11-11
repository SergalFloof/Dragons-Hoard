package dragonshoard.forestry.apiculture.trigger;

import dragonshoard.forestry.core.triggers.Trigger;

public class ApicultureTriggers {
	public static Trigger noFrames;
	public static Trigger missingQueen;
	public static Trigger missingDrone;

	public static void initialize() {
		noFrames = new TriggerNoFrames();

		missingQueen = new TriggerMissingQueen();
		missingDrone = new TriggerMissingDrone();
	}
}

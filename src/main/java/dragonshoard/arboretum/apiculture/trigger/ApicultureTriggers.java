package dragonshoard.arboretum.apiculture.trigger;

import dragonshoard.arboretum.core.triggers.Trigger;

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

package dragonshoard.arboretum.api.fuels;

import net.minecraft.world.level.material.Fluid;

public class EngineBronzeFuel {
	private final Fluid liquid;
	private final int powerPerCycle;
	private final int burnDuration;
	private final int dissipationMultiplier;

	public EngineBronzeFuel(Fluid liquid, int powerPerCycle, int burnDuration, int dissipationMultiplier) {
		this.liquid = liquid;
		this.powerPerCycle = powerPerCycle;
		this.burnDuration = burnDuration;
		this.dissipationMultiplier = dissipationMultiplier;
	}

	/**
	 * Fluid used as fuel for a biogas engine.
	 */
	public Fluid getLiquid() {
		return liquid;
	}

	/**
	 * Power produced by this fuel per work cycle of the engine.
	 */
	public int getPowerPerCycle() {
		return powerPerCycle;
	}

	/**
	 * Number of work cycles a single unit of this fuel lasts.
	 */
	public int getBurnDuration() {
		return burnDuration;
	}

	/**
	 * Multiplier applied to the normal heat dissipation rate of 1
	 * when using this fuel type.
	 */
	public int getDissipationMultiplier() {
		return dissipationMultiplier;
	}
}
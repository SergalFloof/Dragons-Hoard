package dragonshoard.arboretum.factory.circuits;

import dragonshoard.arboretum.core.circuits.Circuit;
import dragonshoard.arboretum.core.circuits.ISpeedUpgradable;

public class CircuitSpeedUpgrade extends Circuit {

	private final double speedBoost;
	private final float powerDraw;

	public CircuitSpeedUpgrade(String uid, double speedBoost, float powerDraw) {
		super(uid);
		this.speedBoost = speedBoost;
		this.powerDraw = powerDraw;
	}

	@Override
	public boolean isCircuitable(Object tile) {
		return tile instanceof ISpeedUpgradable;
	}

	@Override
	public void onInsertion(int slot, Object tile) {
		if (!isCircuitable(tile)) {
			return;
		}
		if (tile instanceof ISpeedUpgradable) {
			ISpeedUpgradable machine = (ISpeedUpgradable) tile;
			machine.applySpeedUpgrade(speedBoost, powerDraw);
		}
	}

	@Override
	public void onLoad(int slot, Object tile) {
		onInsertion(slot, tile);
	}

	@Override
	public void onRemoval(int slot, Object tile) {
		if (!isCircuitable(tile)) {
			return;
		}
		if (tile instanceof ISpeedUpgradable) {
			ISpeedUpgradable machine = (ISpeedUpgradable) tile;
			machine.applySpeedUpgrade(-speedBoost, -powerDraw);
		}
	}

	@Override
	public void onTick(int slot, Object tile) {
	}
}

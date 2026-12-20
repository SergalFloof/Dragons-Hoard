package dragonshoard.arboretum.farming.circuits;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.IFarmCircuit;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import dragonshoard.arboretum.api.farming.IFarmLogic;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.core.circuits.Circuit;

public class CircuitFarmLogic extends Circuit implements IFarmCircuit {

	private final IFarmLogic logic;
	private boolean isManual = false;

	public CircuitFarmLogic(String uid, IFarmProperties instance, boolean manual) {
		super(uid);
		this.logic = instance.getLogic(manual);
	}

	@SuppressWarnings("unused")
	public CircuitFarmLogic(String uid, IFarmLogic logic) {
		super(uid);
		this.logic = logic;
	}

	@Override
	public String getUnlocalizedName() {
		return logic.getUnlocalizedName();
	}

	@Override
	public String getLocalizedName() {
		return logic.getName();
	}

	@Override
	public IFarmLogic getFarmLogic() {
		return logic;
	}

	/**
	 * @deprecated TODO: Remove this method in 1.13
	 */
	@Deprecated
	public CircuitFarmLogic setManual() {
		isManual = true;
		return this;
	}

	@Override
	public boolean isCircuitable(Object tile) {
		return tile instanceof IFarmHousing;
	}

	@Nullable
	private IFarmHousing getCircuitable(Object tile) {
		if (!isCircuitable(tile)) {
			return null;
		}
		return (IFarmHousing) tile;
	}

	@Override
	public void onInsertion(int slot, Object tile) {
		IFarmHousing housing = getCircuitable(tile);
		if (housing == null) {
			return;
		}

		logic.setManual(isManual);

		housing.setFarmLogic(FarmDirection.values()[slot], logic);
	}

	@Override
	public void onLoad(int slot, Object tile) {
		onInsertion(slot, tile);
	}

	@Override
	public void onRemoval(int slot, Object tile) {
		IFarmHousing farmHousing = getCircuitable(tile);
		if (farmHousing == null) {
			return;
		}

		farmHousing.resetFarmLogic(FarmDirection.values()[slot]);
	}

	@Override
	public void onTick(int slot, Object tile) {
	}

}

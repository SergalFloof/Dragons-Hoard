package dragonshoard.forestry.api.farming;

import dragonshoard.forestry.api.circuits.ICircuit;

public interface IFarmCircuit extends ICircuit {

	IFarmLogic getFarmLogic();
}

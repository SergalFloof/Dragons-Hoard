package dragonshoard.arboretum.api.farming;

import dragonshoard.arboretum.api.circuits.ICircuit;

public interface IFarmCircuit extends ICircuit {

	IFarmLogic getFarmLogic();
}

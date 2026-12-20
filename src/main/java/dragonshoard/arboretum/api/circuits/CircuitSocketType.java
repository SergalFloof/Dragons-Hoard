package dragonshoard.arboretum.api.circuits;

public enum CircuitSocketType implements ICircuitSocketType {
	NONE("none"),
	FARM("dragonshoard.arboretum.farm"),
	ELECTRIC_ENGINE("dragonshoard.arboretum.electric.engine"),
	MACHINE("dragonshoard.arboretum.machine");

	private final String uid;

	CircuitSocketType(String uid) {
		this.uid = uid;
	}

	@Override
	public String getUid() {
		return uid;
	}

	@Override
	public boolean equals(ICircuitSocketType socketType) {
		return uid.equals(socketType.getUid());
	}
}

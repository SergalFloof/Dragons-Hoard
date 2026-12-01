package dragonshoard.forestry.core.circuits;

import dragonshoard.forestry.api.circuits.ICircuitSocketType;

public enum AlvearyCircuitSocketType implements ICircuitSocketType {

    STIMULATOR("dragonshoard.forestry.alveary.stimulator");

    private final String uid;

    AlvearyCircuitSocketType(String uid) {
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
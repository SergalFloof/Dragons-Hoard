package dragonshoard.arboretum.core.circuits;

import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;

public final class AlvearyCircuitRegistration {

    public static final ICircuitLayout STIMULATOR_LAYOUT =
            new CircuitLayout(
                    "alveary.stimulator",
                    AlvearyCircuitSocketType.STIMULATOR
            );

    private AlvearyCircuitRegistration() {
    }

    public static void register() {
        ChipsetManager.circuitRegistry.registerLayout(STIMULATOR_LAYOUT);

        for (AlvearySimulatorCircuitType type
                : AlvearySimulatorCircuitType.values()) {
            new StimulatorCircuit(type, STIMULATOR_LAYOUT);
        }
    }
}
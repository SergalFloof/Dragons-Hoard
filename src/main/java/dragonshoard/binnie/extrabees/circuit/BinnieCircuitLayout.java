
package dragonshoard.binnie.extrabees.circuit;

import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.api.circuits.ICircuitSocketType;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;

public class BinnieCircuitLayout implements ICircuitLayout {

    private final String uid;
    private final ICircuitSocketType socketType;

    public BinnieCircuitLayout(
            final String uid,
            final ICircuitSocketType socketType
    ) {
        this.uid = uid;
        this.socketType = socketType;

        ChipsetManager.circuitRegistry.registerLayout(this);
    }

    @Override
    public String getUID() {
        return "dragonshoard.binnie.circuitLayout" + this.uid;
    }

    @Override
    public String getName() {
        return Translator.translateToLocal(
        		Constants.EXTRA_BEES_MOD_ID
                        + ".circuit.layout."
                        + uid.toLowerCase()
        );
    }

    @Override
    public String getUsage() {
        return Translator.translateToLocal(
        		Constants.EXTRA_BEES_MOD_ID
                        + ".circuit.layout."
                        + uid.toLowerCase()
                        + ".usage"
        );
    }

    @Override
    public ICircuitSocketType getSocketType() {
        return this.socketType;
    }
}

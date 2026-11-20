
package dragonshoard.forestry.core.circuits;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.ICircuit;
import dragonshoard.forestry.core.utils.Translator;

public abstract class Circuit implements ICircuit {

    private final String uid;
    private final String unlocalizedName;
    private final List<String> tooltips = new ArrayList<>();

    /**
     * Creates a standard Forestry circuit.
     */
    protected Circuit(String uid) {
        this(
                uid,
                "dragonshoard.forestry." + uid,
                "for.circuit." + uid
        );
    }

    /**
     * Creates a circuit with custom identifiers.
     * Used when integrating circuits from other Forestry modules.
     */
    protected Circuit(
            String uid,
            String registryUid,
            String unlocalizedName
    ) {
        this.uid = registryUid;
        this.unlocalizedName = unlocalizedName;

        ChipsetManager.circuitRegistry.registerCircuit(this);
    }

    @Override
    public String getUID() {
        return this.uid;
    }

    @Override
    public String getUnlocalizedName() {
        return this.unlocalizedName;
    }

    /**
     * Adds an additional tooltip line to this circuit.
     */
    public void addTooltipString(String string) {
        this.tooltips.add(string);
    }

    @Override
    public void addTooltip(List<String> list) {
        list.add(getLocalizedName());

        int i = 1;
        while (true) {
            String unlocalizedDescription =
                    getUnlocalizedName() + ".description." + i;

            String description =
                    Translator.translateToLocal(unlocalizedDescription);

            if (description.endsWith(unlocalizedDescription)) {
                break;
            }

            list.add(" - " + description);
            i++;
        }

        for (String tooltip : this.tooltips) {
            list.add(" - " + tooltip);
        }
    }

    @Override
    public boolean isCircuitable(Object tile) {
        return false;
    }

    @Override
    public void onInsertion(int slot, Object tile) {
    }

    @Override
    public void onLoad(int slot, Object tile) {
    }

    @Override
    public void onRemoval(int slot, Object tile) {
    }

    @Override
    public void onTick(int slot, Object tile) {
    }
}

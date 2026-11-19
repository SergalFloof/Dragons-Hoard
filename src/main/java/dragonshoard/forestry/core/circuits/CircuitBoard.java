package dragonshoard.forestry.core.circuits;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;

import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.CircuitSocketType;
import dragonshoard.forestry.api.circuits.ICircuit;
import dragonshoard.forestry.api.circuits.ICircuitBoard;
import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.api.circuits.ICircuitSocketType;
import dragonshoard.forestry.core.utils.Translator;

public class CircuitBoard implements ICircuitBoard {

    private final EnumCircuitBoardType type;

    @Nullable
    private final ICircuitLayout layout;

    private final ICircuit[] circuits;

    public CircuitBoard(
            EnumCircuitBoardType type,
            @Nullable ICircuitLayout layout,
            ICircuit[] circuits
    ) {
        this.type = type;
        this.layout = layout;
        this.circuits = circuits;
    }

    public CircuitBoard(CompoundTag tag) {
        int typeOrdinal = tag.getShort("T");
        EnumCircuitBoardType[] types = EnumCircuitBoardType.values();

        if (typeOrdinal < 0 || typeOrdinal >= types.length) {
            typeOrdinal = 0;
        }

        this.type = types[typeOrdinal];

        // Layout
        ICircuitLayout circuitLayout = null;

        if (tag.contains("LY")) {
            circuitLayout = ChipsetManager.circuitRegistry.getLayout(
                    tag.getString("LY")
            );
        }

        if (circuitLayout == null) {
            circuitLayout = ChipsetManager.circuitRegistry.getDefaultLayout();
        }

        this.layout = circuitLayout;

        // Circuits
        this.circuits = new ICircuit[4];

        for (int i = 0; i < circuits.length; i++) {
            String circuitKey = "CA.I" + i;

            if (!tag.contains(circuitKey)) {
                continue;
            }

            ICircuit circuit = ChipsetManager.circuitRegistry.getCircuit(
                    tag.getString(circuitKey)
            );

            if (circuit != null) {
                circuits[i] = circuit;
            }
        }
    }

    @Override
    public int getPrimaryColor() {
        return type.getPrimaryColor();
    }

    @Override
    public int getSecondaryColor() {
        return type.getSecondaryColor();
    }

    @Override
    public void addTooltip(List<String> list) {
        if (layout != null) {
            list.add(ChatFormatting.GOLD + layout.getUsage() + ":");

            List<String> extendedTooltip = new ArrayList<>();

            for (ICircuit circuit : circuits) {
                if (circuit != null) {
                    circuit.addTooltip(extendedTooltip);
                }
            }

            if (Screen.hasShiftDown() || extendedTooltip.size() <= 4) {
                list.addAll(extendedTooltip);
            } else {
                list.add(ChatFormatting.ITALIC
                        + "<"
                        + Translator.translateToLocal("for.gui.tooltip.tmi")
                        + ">");
            }
        } else {
            int socketCount = type.getSockets();

            String localizationKey =
                    "item.dragonshoard.forestry.circuitboard.tooltip."
                    + (socketCount == 1 ? "singular" : "plural");

            String tooltip = Translator.translateToLocalFormatted(
                    localizationKey,
                    socketCount
            );

            list.add(tooltip);
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putShort("T", (short) type.ordinal());

        // Layout
        if (layout != null) {
            tag.putString("LY", layout.getUID());
        }

        // Circuits
        for (int i = 0; i < circuits.length; i++) {
            ICircuit circuit = circuits[i];

            if (circuit == null) {
                continue;
            }

            tag.putString("CA.I" + i, circuit.getUID());
        }

        return tag;
    }

    @Override
    public void onInsertion(Object tile) {
        for (int i = 0; i < circuits.length; i++) {
            ICircuit circuit = circuits[i];

            if (circuit != null) {
                circuit.onInsertion(i, tile);
            }
        }
    }

    @Override
    public void onLoad(Object tile) {
        for (int i = 0; i < circuits.length; i++) {
            ICircuit circuit = circuits[i];

            if (circuit != null) {
                circuit.onLoad(i, tile);
            }
        }
    }

    @Override
    public void onRemoval(Object tile) {
        for (int i = 0; i < circuits.length; i++) {
            ICircuit circuit = circuits[i];

            if (circuit != null) {
                circuit.onRemoval(i, tile);
            }
        }
    }

    @Override
    public void onTick(Object tile) {
        for (int i = 0; i < circuits.length; i++) {
            ICircuit circuit = circuits[i];

            if (circuit != null) {
                circuit.onTick(i, tile);
            }
        }
    }

    @Override
    public ICircuit[] getCircuits() {
        return circuits;
    }

    @Override
    public ICircuitSocketType getSocketType() {
        if (layout == null) {
            return CircuitSocketType.NONE;
        }

        return layout.getSocketType();
    }
}

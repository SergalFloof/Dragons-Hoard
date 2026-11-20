package dragonshoard.forestry.botany.farming;

import com.google.common.base.Preconditions;


import dragonshoard.binnie.core.circuits.BinnieCircuit;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.api.farming.IFarmHousing;
import dragonshoard.forestry.botany.EnumHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class CircuitGarden extends BinnieCircuit {

    private boolean isManual;
    private final GardenLogic logic;

    public CircuitGarden(
            EnumMoisture moisture,
            @Nullable EnumAcidity ph,
            boolean manual,
            boolean fertilised,
            ItemStack recipe,
            ItemStack icon
    ) {
        super(getName(moisture, ph, manual, fertilised), 4, getLayout(manual), recipe);

        isManual = manual;
        logic = new GardenLogic(
                moisture,
                ph,
                isManual,
                fertilised,
                icon,
                I18N.localise(getUnlocalizedName())
        );

        String info = I18N.localise("botany.moisture")
                + ": " + EnumHelper.getLocalisedName(moisture, true)
                + ChatFormatting.GRAY + ", ";

        if (ph != null) {
            info += I18N.localise("botany.ph")
                    + ": " + EnumHelper.getLocalisedName(ph, true)
                    + ChatFormatting.GRAY + ", ";
        }

        String fertilizedKey = fertilised
                ? "for.dragonshoard.binnie.circuit.garden.fertilized"
                : "for.dragonshoard.binnie.circuit.garden.unfertilized";

        info += (fertilised ? ChatFormatting.GREEN : ChatFormatting.RED)
                + I18N.localise(fertilizedKey)
                + ChatFormatting.GRAY;

        addTooltipString(I18N.localise("for.dragonshoard.binnie.circuit.garden.info", info));
    }

    private static ICircuitLayout getLayout(boolean manual) {
        String layoutUid = manual
                ? "dragonshoard.forestry.farms.manual"
                : "dragonshoard.forestry.farms.managed";

        ICircuitLayout layout = ChipsetManager.circuitRegistry.getLayout(layoutUid);

        Preconditions.checkState(
                layout != null,
                "Couldn't find Forestry circuit layout %s.",
                layoutUid
        );

        return layout;
    }

    private static String getName(
            EnumMoisture moisture,
            @Nullable EnumAcidity ph,
            boolean manual,
            boolean fertilised
    ) {
        String name = "garden." + moisture.getSerializedName();

        if (ph != null) {
            name += "." + ph.getSerializedName();
        }

        if (manual) {
            name += ".manual";
        }

        if (fertilised) {
            name += ".fert";
        }

        return name;
    }

    public CircuitGarden setManual() {
        isManual = true;
        return this;
    }

    @Override
    public boolean isCircuitable(Object tile) {
        return tile instanceof IFarmHousing;
    }

    @Nullable
    private IFarmHousing getCircuitable(Object tile) {
        if (tile instanceof IFarmHousing housing) {
            return housing;
        }

        return null;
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
        // Intentionally unused.
    }
}
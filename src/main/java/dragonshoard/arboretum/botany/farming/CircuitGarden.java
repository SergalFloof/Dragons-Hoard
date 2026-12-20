
package dragonshoard.arboretum.botany.farming;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.botany.gardening.EnumAcidity;
import dragonshoard.arboretum.api.botany.gardening.EnumMoisture;
import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import dragonshoard.arboretum.botany.EnumHelper;
import dragonshoard.arboretum.core.circuits.Circuit;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;

public class CircuitGarden extends Circuit {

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
        super(
                getName(moisture, ph, manual, fertilised),
                "for.dragonshoard.arboretum.circuit."
                        + getName(moisture, ph, manual, fertilised),
                "for.dragonshoard.arboretum.circuit."
                        + getName(moisture, ph, manual, fertilised)
        );

        isManual = manual;

        ICircuitLayout layout = getLayout(manual);

        if (!recipe.isEmpty()) {
            ChipsetManager.solderManager.addRecipe(layout, recipe, this);
        }

        logic = new GardenLogic(
                moisture,
                ph,
                isManual,
                fertilised,
                icon,
                Translator.translateToLocal(getUnlocalizedName())
        );

        String info = Translator.translateToLocal("botany.moisture")
                + ": " + EnumHelper.getLocalisedName(moisture, true)
                + ChatFormatting.GRAY + ", ";

        if (ph != null) {
            info += Translator.translateToLocal("botany.ph")
                    + ": " + EnumHelper.getLocalisedName(ph, true)
                    + ChatFormatting.GRAY + ", ";
        }

        String fertilizedKey = fertilised
                ? "for.dragonshoard.arboretum.circuit.garden.fertilized"
                : "for.dragonshoard.arboretum.circuit.garden.unfertilized";

        info += (fertilised ? ChatFormatting.GREEN : ChatFormatting.RED)
                + Translator.translateToLocal(fertilizedKey)
                + ChatFormatting.GRAY;

        addTooltipString(
        		Translator.translateToLocalFormatted(
                        "for.dragonshoard.arboretum.circuit.garden.info",
                        info
                )
        );
    }

    private static ICircuitLayout getLayout(boolean manual) {
        String layoutUid = manual
                ? "dragonshoard.arboretum.farms.manual"
                : "dragonshoard.arboretum.farms.managed";

        ICircuitLayout layout =
                ChipsetManager.circuitRegistry.getLayout(layoutUid);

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
        IFarmHousing housing = getCircuitable(tile);

        if (housing == null) {
            return;
        }

        housing.resetFarmLogic(FarmDirection.values()[slot]);
    }

    @Override
    public void onTick(int slot, Object tile) {
        // Intentionally unused.
    }
}

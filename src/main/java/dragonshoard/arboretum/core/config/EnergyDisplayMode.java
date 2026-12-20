package dragonshoard.arboretum.core.config;

import java.text.NumberFormat;
import java.util.Locale;

public enum EnergyDisplayMode {
    RF("RF", 1.0f),
    FE("FE", 1.0f),
    MJ("MJ", 0.1f),
    TESLA("T", 1.0f);

    private final String energyName;
    private final float factor;

    EnergyDisplayMode(String energyName, float factor) {
        this.energyName = energyName;
        this.factor = factor;
    }

    public String formatRate(int energy) {
        return String.format("%s %s/t", formatEnergyNum(energy), energyName);
    }

    public String formatEnergyValue(int energy) {
        return String.format("%s %s", formatEnergyNum(energy), energyName);
    }

    private String formatEnergyNum(int energy) {
        NumberFormat numberFormat =
                NumberFormat.getIntegerInstance(Locale.getDefault());
        float amount = energy * factor;
        return numberFormat.format(amount);
    }
}
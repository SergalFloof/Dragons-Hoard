
package dragonshoard.arboretum.genetics.machine.acclimatiser;

import dragonshoard.arboretum.api.genetics.acclimatiser.IToleranceType;
import net.minecraft.world.item.ItemStack;

public enum ToleranceType implements IToleranceType {
    Temperature,
    Humidity;

    @Override
    public float getEffect(final ItemStack stack) {
        switch (this) {
            case Temperature:
                return Acclimatiser.getTemperatureEffect(stack);

            case Humidity:
                return Acclimatiser.getHumidityEffect(stack);

            default:
                return 0.0f;
        }
    }
}

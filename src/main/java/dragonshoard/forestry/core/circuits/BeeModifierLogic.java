package dragonshoard.forestry.core.circuits;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class BeeModifierLogic {

    private final Map<EnumBeeModifier, Float[]> modifiers;
    private final List<EnumBeeBooleanModifier> booleanModifiers;

    public BeeModifierLogic() {
        this.modifiers = new HashMap<>();
        this.booleanModifiers = new ArrayList<>();
    }

    public float getModifier(EnumBeeModifier modifier, float currentModifier) {
        if (!modifiers.containsKey(modifier)) {
            return 1.0f;
        }

        float multiplier = modifiers.get(modifier)[0];
        float limit = modifiers.get(modifier)[1];

        if (limit >= 1.0f) {
            if (limit <= currentModifier) {
                return 1.0f;
            }

            return Math.min(limit / currentModifier, multiplier);
        } else {
            if (limit >= currentModifier) {
                return 1.0f;
            }

            return Math.max(limit / currentModifier, multiplier);
        }
    }

    public boolean getModifier(EnumBeeBooleanModifier modifier) {
        return booleanModifiers.contains(modifier);
    }

    public void setModifier(EnumBeeBooleanModifier modifier) {
        if (!booleanModifiers.contains(modifier)) {
            booleanModifiers.add(modifier);
        }
    }

    public void setModifier(EnumBeeModifier modifier, float multiplier, float max) {
        modifiers.put(modifier, new Float[]{multiplier, max});
    }

    public void addInformation(ItemStack stack, List<Component> tooltip) {
        for (Map.Entry<EnumBeeModifier, Float[]> entry : modifiers.entrySet()) {
            EnumBeeModifier modifier = entry.getKey();
            Float[] values = entry.getValue();

            String modifierName = modifier.getName();

            float multiplier = values[0];
            float limit = values[1];

            if (multiplier < 0.01f) {
                multiplier = 0.0f;
            }

            if (limit < 0.01f) {
                limit = 0.0f;
            }

            String formatKey = limit >= 1.0f
                    ? "bee.modifier.format.max"
                    : "bee.modifier.format.min";

            String valueString = Translator.translateToLocalFormatted(
                    formatKey,
                    multiplier,
                    limit
            );

            tooltip.add(Component.literal(modifierName + ": " + valueString));
        }
    }
}
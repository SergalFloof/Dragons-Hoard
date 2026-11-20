
package dragonshoard.binnie.botany;

import dragonshoard.binnie.botany.api.IBotanyColored;
import dragonshoard.binnie.botany.api.gardening.EnumAcidity;
import dragonshoard.binnie.botany.api.gardening.EnumMoisture;
import dragonshoard.binnie.botany.api.gardening.EnumSoilType;
import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.core.ModId;
import dragonshoard.binnie.core.util.I18N;

import net.minecraft.ChatFormatting;

public class EnumHelper {

    public static String getLocalisedName(
            final IBotanyColored enumClass,
            boolean withColor
    ) {
        String localisedName = I18N.localise(
                ModId.BOTANY,
                getKeyGroup(enumClass) + '.' + enumClass.getSerializedName()
        );

        ChatFormatting color = enumClass.getColor();

        if (withColor && color != null) {
            localisedName = color + localisedName;
        }

        return localisedName;
    }

    private static String getKeyGroup(final IBotanyColored enumClass) {
        if (enumClass instanceof EnumAcidity) {
            return "ph";
        } else if (enumClass instanceof EnumMoisture) {
            return "moisture";
        } else if (enumClass instanceof EnumSoilType) {
            return "soil";
        } else if (enumClass instanceof EnumFlowerColor) {
            return "color";
        }

        return "unknown";
    }
}

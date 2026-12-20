
package dragonshoard.arboretum.botany;

import dragonshoard.arboretum.api.botany.IBotanyColored;
import dragonshoard.arboretum.api.botany.gardening.EnumAcidity;
import dragonshoard.arboretum.api.botany.gardening.EnumMoisture;
import dragonshoard.arboretum.api.botany.gardening.EnumSoilType;
import dragonshoard.arboretum.api.botany.genetics.EnumFlowerColor;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;

public class EnumHelper {

    public static String getLocalisedName(
            final IBotanyColored enumClass,
            boolean withColor
    ) {
        String localisedName = Translator.translateToLocal(
        		"botany." + getKeyGroup(enumClass) + '.' + enumClass.getSerializedName()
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

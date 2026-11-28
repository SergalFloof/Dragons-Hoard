
package dragonshoard.forestry.botany;

import dragonshoard.forestry.api.botany.IBotanyColored;
import dragonshoard.forestry.api.botany.gardening.EnumAcidity;
import dragonshoard.forestry.api.botany.gardening.EnumMoisture;
import dragonshoard.forestry.api.botany.gardening.EnumSoilType;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.ChatFormatting;

public class EnumHelper {

    public static String getLocalisedName(
            final IBotanyColored enumClass,
            boolean withColor
    ) {
        String localisedName = Translator.translateToLocal(
        		Constants.MOD_ID +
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

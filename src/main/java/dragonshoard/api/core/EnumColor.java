package dragonshoard.api.core;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.StringRepresentable;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@Deprecated
public enum EnumColor implements StringRepresentable {

    BLACK,
    RED,
    GREEN,
    BROWN,
    BLUE,
    PURPLE,
    CYAN,
    LIGHT_GRAY,
    GRAY,
    PINK,
    LIME,
    YELLOW,
    LIGHT_BLUE,
    MAGENTA,
    ORANGE,
    WHITE;

    public static final EnumColor[] VALUES = values();

    public static final String[] DYES = {
            "dyeBlack", "dyeRed", "dyeGreen", "dyeBrown",
            "dyeBlue", "dyePurple", "dyeCyan", "dyeLightGray",
            "dyeGray", "dyePink", "dyeLime", "dyeYellow",
            "dyeLightBlue", "dyeMagenta", "dyeOrange", "dyeWhite"
    };

    public static final String[] NAMES = {
            "Black", "Red", "Green", "Brown",
            "Blue", "Purple", "Cyan", "LightGray",
            "Gray", "Pink", "Lime", "Yellow",
            "LightBlue", "Magenta", "Orange", "White"
    };

    public static final int[] DARK_HEX = {
            2960685, 10696757, 3755038, 6044196,
            3424674, 8667071, 3571870, 8947848,
            4473924, 15041952, 4172342, 13615665,
            8362705, 16737535, 16738816, 16777215
    };

    public static final int[] LIGHT_HEX = {
            1578004, 12462887, 32526, 8998957,
            2437523, 8271039, 2725785, 10528679,
            8026746, 14250393, 3790126, 16767260,
            6728447, 14238662, 15366197, 15000804
    };

    @OnlyIn(Dist.CLIENT)
    private static TextureAtlasSprite[] brushSprites;

    public int getDarkHex() {
        return DARK_HEX[ordinal()];
    }

    public int getLightHex() {
        return LIGHT_HEX[ordinal()];
    }

    public static EnumColor fromId(int id) {
        if (id < 0 || id >= VALUES.length) {
            return WHITE;
        }

        return VALUES[id];
    }

    public static EnumColor fromDye(String dyeTag) {
        for (int id = 0; id < DYES.length; id++) {
            if (DYES[id].equals(dyeTag)) {
                return VALUES[id];
            }
        }

        return null;
    }

    public static EnumColor fromName(String name) {
        for (int id = 0; id < NAMES.length; id++) {
            if (NAMES[id].equals(name)) {
                return VALUES[id];
            }
        }

        return null;
    }

    public static EnumColor getRand() {
        return VALUES[ThreadLocalRandom.current().nextInt(VALUES.length)];
    }

    public EnumColor getNext() {
        return VALUES[(ordinal() + 1) % VALUES.length];
    }

    public EnumColor getPrevious() {
        return VALUES[(ordinal() + VALUES.length - 1) % VALUES.length];
    }

    public EnumColor inverse() {
        return VALUES[15 - ordinal()];
    }

    public String getTag() {
        return "color." + getBasicTag();
    }

    public String getBasicTag() {
        return name().replace("_", ".").toLowerCase(Locale.ENGLISH);
    }

    @Override
    public String getSerializedName() {
        return NAMES[ordinal()];
    }

    /**
     * Legacy name retained for compatibility with older BuildCraft code.
     */
    @Deprecated
    public String func_176610_l() {
        return getSerializedName();
    }

    public String getLocalizedName() {
        return Component.translatable(getTag()).getString();
    }

    public String getDye() {
        return DYES[ordinal()];
    }

    @Override
    public String toString() {
        String[] words = name().replace("_", " ").split(" ");
        StringBuilder builder = new StringBuilder();

        for (String word : words) {
            builder.append(word.charAt(0))
                    .append(word.substring(1).toLowerCase(Locale.ENGLISH))
                    .append(" ");
        }

        return builder.toString().trim();
    }

    @OnlyIn(Dist.CLIENT)
    public static void registerSprites(TextureAtlasSprite[] sprites) {
        brushSprites = sprites;
    }

    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getSprite() {
        if (brushSprites == null || ordinal() >= brushSprites.length) {
            return null;
        }

        return brushSprites[ordinal()];
    }
}
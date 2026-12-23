package dragonshoard.api.pipes.core;

import java.util.Arrays;

public class PipeFaceTex {

    private static final int SINGLE_WHITE_SPRITES_COUNT = 64;

    private static final PipeFaceTex[] SINGLE_WHITE_SPRITES;

    private static final int[] EMPTY_INT_ARRAY = new int[0];

    public static final PipeFaceTex NO_SPRITE =
            new PipeFaceTex(EMPTY_INT_ARRAY);

    static {
        SINGLE_WHITE_SPRITES =
                new PipeFaceTex[SINGLE_WHITE_SPRITES_COUNT];

        for (int i = 0; i < SINGLE_WHITE_SPRITES_COUNT; i++) {
            SINGLE_WHITE_SPRITES[i] = new PipeFaceTex(i);
        }
    }

    private final int[] textures;
    private final int[] colours;
    private final int hash;

    public static PipeFaceTex get(int[] textures, int... colours) {
        if (textures.length == 0) {
            return NO_SPRITE;
        }

        if (textures.length == 1) {
            if (colours.length == 0 || colours[0] == -1) {
                return get(textures[0]);
            }

            return new PipeFaceTex(textures, colours);
        }

        return new PipeFaceTex(textures, colours);
    }

    public static PipeFaceTex get(int... textures) {
        return get(textures, EMPTY_INT_ARRAY);
    }

    public static PipeFaceTex get(int singleTexture) {
        if (singleTexture >= 0
                && singleTexture < SINGLE_WHITE_SPRITES_COUNT) {
            return SINGLE_WHITE_SPRITES[singleTexture];
        }

        return new PipeFaceTex(singleTexture);
    }

    private PipeFaceTex(int[] textures, int... colours) {
        this.textures = Arrays.copyOf(textures, textures.length);
        this.colours = Arrays.copyOf(colours, colours.length);

        for (int i = 0; i < this.colours.length; i++) {
            this.colours[i] &= 0xFFFFFF;
        }

        if (textures.length == 0) {
            this.hash = -1;
        } else if (textures.length == 1) {
            this.hash = textures[0] + getColour(0) + 1;
        } else {
            int count = getCount();
            int[] colourArray = this.colours;

            if (colourArray.length < count) {
                colourArray = Arrays.copyOf(colourArray, count);

                for (int i = this.colours.length; i < count; i++) {
                    colourArray[i] = -1;
                }
            }

            this.hash = Arrays.hashCode(colourArray)
                    + 31 * Arrays.hashCode(this.textures);
        }
    }

    private PipeFaceTex(int... textures) {
        this(textures, EMPTY_INT_ARRAY);
    }

    private PipeFaceTex(int singleTexture) {
        this.textures = new int[]{singleTexture};
        this.colours = EMPTY_INT_ARRAY;
        this.hash = singleTexture;
    }

    public int getCount() {
        return textures.length;
    }

    public int getTexture(int index) {
        return textures[index];
    }

    public int getColour(int index) {
        if (index >= colours.length) {
            return -1;
        }

        return colours[index];
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }

        if (obj == null || obj.getClass() != getClass()) {
            return false;
        }

        PipeFaceTex other = (PipeFaceTex) obj;

        if (hash != other.hash) {
            return false;
        }

        if (!Arrays.equals(textures, other.textures)) {
            return false;
        }

        for (int i = textures.length - 1; i >= 0; i--) {
            if (getColour(i) != other.getColour(i)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public int hashCode() {
        return hash;
    }

    public static PipeFaceTex ___testing_create_single(int single) {
        return new PipeFaceTex(single);
    }
}
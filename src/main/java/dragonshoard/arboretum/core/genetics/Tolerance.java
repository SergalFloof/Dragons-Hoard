
package dragonshoard.arboretum.core.genetics;

import java.util.Locale;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.core.config.Constants;

public enum Tolerance {
    NONE(0, 0),

    BOTH_1(-1, 1),
    BOTH_2(-2, 2),
    BOTH_3(-3, 3),
    BOTH_4(-4, 4),
    BOTH_5(-5, 5),

    UP_1(0, 1),
    UP_2(0, 2),
    UP_3(0, 3),
    UP_4(0, 4),
    UP_5(0, 5),

    DOWN_1(-1, 0),
    DOWN_2(-2, 0),
    DOWN_3(-3, 0),
    DOWN_4(-4, 0),
    DOWN_5(-5, 0);

    private final int[] bounds;
    private final String uid;

    Tolerance(int lowerBound, int upperBound) {
        this.bounds = new int[]{lowerBound, upperBound};
        this.uid = Constants.MOD_ID + ".tolerance" + capitalize(toString());;
    }

    public static Tolerance get(EnumTolerance tolerance) {
        return values()[tolerance.ordinal()];
    }

    public static <T extends Enum<T>> boolean canTolerate(
            T base,
            T test,
            EnumTolerance tolerance
    ) {
        return get(tolerance).canTolerate(base, test);
    }

    @Override
    public String toString() {
        return super.toString().toLowerCase(Locale.ENGLISH).replace("_", "");
    }

    public String getUID() {
        return uid;
    }

    public int[] getBounds() {
        return bounds;
    }

    public IAllele getAllele() {
        return AlleleManager.alleleRegistry.getAllele(getUID());
    }

    public <T extends Enum<T>> boolean canTolerate(T base, T test) {
        return test.ordinal() <= base.ordinal() + bounds[1]
                && test.ordinal() >= base.ordinal() + bounds[0];
    }

    private static String capitalize(String value) {
        if (value.isEmpty()) {
            return value;
        }

        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}

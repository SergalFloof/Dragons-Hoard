package dragonshoard.arboretum.decor.multifence;

import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;
import net.minecraft.world.item.ItemStack;

public class MultiFenceRecipePattern {

    public static final MultiFenceRecipePattern[] VALUES = {
            new MultiFenceRecipePattern(0, 2, "010" + "0 0" + "   "),
            new MultiFenceRecipePattern(0, 1, "000" + "0 0" + "   "),
            new MultiFenceRecipePattern(1, 2, "010" + "0 0" + " 1 "),
            new MultiFenceRecipePattern(1, 1, "000" + "0 0" + " 0 "),
            new MultiFenceRecipePattern(2, 2, " 1 " + "0 0" + "010"),
            new MultiFenceRecipePattern(2, 1, " 0 " + "0 0" + "000")
    };

    private final String pattern;
    private final int size;
    private final int typeCount;

    private MultiFenceRecipePattern(
            final int size,
            final int typeCount,
            final String pattern
    ) {
        this.size = size;
        this.typeCount = typeCount;
        this.pattern = pattern;
    }

    public String getPattern() {
        return this.pattern;
    }

    public int getTypeCount() {
        return this.typeCount;
    }

    public boolean matches(final String recipePattern) {
        return this.pattern.contains(recipePattern);
    }

    public ItemStack createFence(
            final CarpentryWoodMaterial primary,
            final CarpentryWoodMaterial secondary
    ) {
        return MultiFenceManager.createFence(
                primary,
                secondary,
                new FenceType(this.size, false, false),
                3
        );
    }
}
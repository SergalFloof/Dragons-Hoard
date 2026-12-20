
package dragonshoard.arboretum.lepidopterology.genetics.alleles;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflyCocoon;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.alleles.AlleleCategorized;
import dragonshoard.arboretum.lepidopterology.blocks.PropertyCocoon;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class AlleleButterflyCocoon extends AlleleCategorized implements IAlleleButterflyCocoon {

    public static final PropertyCocoon COCOON = new PropertyCocoon("cocoon");
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 2);

    private final Map<ItemStack, Float> loot = new HashMap<>();
    private final String name;

    public AlleleButterflyCocoon(String name, boolean isDominant) {
        super(Constants.MOD_ID, "cocoon", name, isDominant);
        this.name = name;
    }

    private static String getAgeKey(int age) {
        if (age == 0) {
            return "early";
        } else if (age == 1) {
            return "middle";
        } else {
            return "late";
        }
    }

    @Override
    public String getCocoonName() {
        return name;
    }

    @Override
    public ModelResourceLocation getCocoonItemModel(int age) {
        ResourceLocation location = new ResourceLocation(
                Constants.MOD_ID,
                "lepidopterology/cocoons/cocoon_" + name + "_" + getAgeKey(age)
        );

        return new ModelResourceLocation(location, "inventory");
    }

    @Override
    public void clearLoot() {
        loot.clear();
    }

    @Override
    public void addLoot(ItemStack loot, float chance) {
        this.loot.put(loot, chance);
    }

    @Override
    public Map<ItemStack, Float> getCocoonLoot() {
        return Collections.unmodifiableMap(loot);
    }

    @Override
    public int compareTo(IAlleleButterflyCocoon other) {
        return 0;
    }
}

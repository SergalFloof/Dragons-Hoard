package dragonshoard.forestry.apiculture.capabilities;

import javax.annotation.Nullable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.apiculture.IArmorApiarist;

public class ArmorApiarist implements IArmorApiarist {

    public static final ArmorApiarist INSTANCE = new ArmorApiarist();

    protected ArmorApiarist() {
    }

    @Override
    public boolean protectEntity(
            LivingEntity entity,
            ItemStack armor,
            @Nullable String cause,
            boolean doProtect
    ) {
        return true;
    }
}
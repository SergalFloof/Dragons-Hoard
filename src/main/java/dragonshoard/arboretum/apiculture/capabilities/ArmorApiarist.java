package dragonshoard.arboretum.apiculture.capabilities;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.IArmorApiarist;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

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

package dragonshoard.arboretum.apiculture;

import dragonshoard.arboretum.api.apiculture.ApicultureCapabilities;
import dragonshoard.arboretum.api.apiculture.IArmorApiarist;
import dragonshoard.arboretum.api.apiculture.IArmorApiaristHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ArmorApiaristHelper implements IArmorApiaristHelper {

    @Override
    public boolean isArmorApiarist(
            ItemStack stack,
            LivingEntity entity,
            String cause,
            boolean doProtect
    ) {
        if (stack.isEmpty()) {
            return false;
        }

        IArmorApiarist armorApiarist;

        // Legacy support for items implementing the interface directly.
        if (stack.getItem() instanceof IArmorApiarist legacyArmor) {
            armorApiarist = legacyArmor;
        } else {
            // Modern capability-based armor support.
            armorApiarist = stack.getCapability(
                    ApicultureCapabilities.ARMOR_APIARIST
            ).orElse(null);
        }

        return armorApiarist != null
                && armorApiarist.protectEntity(
                        entity,
                        stack,
                        cause,
                        doProtect
                );
    }

    @Override
    public int wearsItems(
            LivingEntity entity,
            String cause,
            boolean doProtect
    ) {
        int count = 0;

        for (ItemStack equipmentStack : entity.getAllSlots()) {
            if (isArmorApiarist(
                    equipmentStack,
                    entity,
                    cause,
                    doProtect
            )) {
                count++;
            }
        }

        return count;
    }
}

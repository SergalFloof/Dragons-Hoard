
package dragonshoard.forestry.apiculture.items;

import javax.annotation.Nullable;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

import dragonshoard.forestry.api.apiculture.ApicultureCapabilities;
import dragonshoard.forestry.api.arboriculture.ArboricultureCapabilities;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.apiculture.capabilities.ArmorApiarist;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.registration.ItemRegistration;

public class ItemArmorApiarist extends ArmorItem implements IItemModelRegister {

    private static final ArmorMaterial APIARIST_ARMOR = new ArmorMaterial() {

        private static final int[] DURABILITY = { 11, 16, 15, 13 };
        private static final int[] DEFENSE = { 1, 2, 3, 1 };

        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return DURABILITY[type.getSlot().getIndex()];
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return DEFENSE[type.getSlot().getIndex()];
        }

        @Override
        public int getEnchantmentValue() {
            return 15;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(
                    ItemRegistration.BEE_COMBS.get()
                            .get(EnumHoneyComb.HONEY, 1)
            );
        }

        @Override
        public String getName() {
            return "forestry:apiarist";
        }

        @Override
        public float getToughness() {
            return 0.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.0F;
        }
    };

    public ItemArmorApiarist(EquipmentSlot equipmentSlot) {
        super(
                APIARIST_ARMOR,
                getArmorType(equipmentSlot),
                new Item.Properties()
        );
    }

    private static ArmorItem.Type getArmorType(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> ArmorItem.Type.HELMET;
            case CHEST -> ArmorItem.Type.CHESTPLATE;
            case LEGS -> ArmorItem.Type.LEGGINGS;
            case FEET -> ArmorItem.Type.BOOTS;
            default -> throw new IllegalArgumentException(
                    "Unsupported armor slot: " + slot
            );
        };
    }

    @Override
    public String getArmorTexture(
            ItemStack stack,
            Entity entity,
            EquipmentSlot slot,
            String type
    ) {
        if (stack.getItem() == ItemRegistration.APIARIST_LEGS.get()) {
            return Constants.MOD_ID + ":"
                    + Constants.TEXTURE_APIARIST_ARMOR_SECONDARY;
        }

        return Constants.MOD_ID + ":"
                + Constants.TEXTURE_APIARIST_ARMOR_PRIMARY;
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
    }

    @Override
    public ICapabilityProvider initCapabilities(
            ItemStack stack,
            @Nullable CompoundTag nbt
    ) {
        return new ICapabilityProvider() {

            private final LazyOptional<dragonshoard.forestry.api.apiculture.IArmorApiarist>
                    apiarist = LazyOptional.of(() -> ArmorApiarist.INSTANCE);

            private final LazyOptional<dragonshoard.forestry.api.core.IArmorNaturalist>
                    naturalist = LazyOptional.empty();

            @Override
            public <T> LazyOptional<T> getCapability(
                    Capability<T> capability,
                    @Nullable Direction side
            ) {
                if (capability == ApicultureCapabilities.ARMOR_APIARIST) {
                    return apiarist.cast();
                }

                if (capability == ArboricultureCapabilities.ARMOR_NATURALIST
                        && getType() == ArmorItem.Type.HELMET) {
                    return naturalist.cast();
                }

                return LazyOptional.empty();
            }
        };
    }
}

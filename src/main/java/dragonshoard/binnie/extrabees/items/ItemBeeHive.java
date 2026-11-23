
package dragonshoard.binnie.extrabees.items;

import dragonshoard.binnie.extrabees.blocks.BlockExtraBeeHives;
import dragonshoard.binnie.extrabees.blocks.type.EnumHiveType;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public class ItemBeeHive extends BlockItem implements IItemModelRegister {

    public ItemBeeHive(Block block) {
        super(block, new Item.Properties().stacksTo(64));
    }

    @Override
    public Component getName(ItemStack stack) {
        EnumHiveType type = getHiveType(stack);

        return Component.translatable(
                "extrabees.block.hive." + type.getSerializedName()
        );
    }

    private EnumHiveType getHiveType(ItemStack stack) {
        CompoundTag blockStateTag = stack.getTagElement("BlockStateTag");

        if (blockStateTag != null
                && blockStateTag.contains(BlockExtraBeeHives.HIVE_TYPE.getName())) {

            String typeName = blockStateTag.getString(
                    BlockExtraBeeHives.HIVE_TYPE.getName()
            );

            for (EnumHiveType type : EnumHiveType.values()) {
                if (type.getSerializedName().equals(typeName)) {
                    return type;
                }
            }
        }

        return EnumHiveType.ROCK;
    }

    public ItemStack get(EnumHiveType type) {
        ItemStack stack = new ItemStack(this);

        CompoundTag blockStateTag = new CompoundTag();
        blockStateTag.putString(
                BlockExtraBeeHives.HIVE_TYPE.getName(),
                type.getSerializedName()
        );

        stack.getOrCreateTag().put("BlockStateTag", blockStateTag);

        return stack;
    }

    /**
     * Adds all hive variants to the supplied creative item list.
     */
    public void addCreativeItems(List<ItemStack> items) {
        for (EnumHiveType type : EnumHiveType.values()) {
            items.add(get(type));
        }
    }


    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
    }
}

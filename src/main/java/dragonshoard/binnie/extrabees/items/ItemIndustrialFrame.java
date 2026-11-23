
package dragonshoard.binnie.extrabees.items;

import dragonshoard.binnie.extrabees.items.types.EnumIndustrialFrame;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class ItemIndustrialFrame extends Item {

    private static final String FRAME_TAG = "frame";

    public ItemIndustrialFrame() {
        super(new Item.Properties()
                .durability(400)
                .stacksTo(1));
    }

    @Nullable
    public static EnumIndustrialFrame getFrame(ItemStack stack) {
        CompoundTag tag = stack.getTag();

        if (tag == null || !tag.contains(FRAME_TAG)) {
            return null;
        }

        int frameId = tag.getInt(FRAME_TAG);

        if (frameId < 0 || frameId >= EnumIndustrialFrame.values().length) {
            return null;
        }

        return EnumIndustrialFrame.values()[frameId];
    }

    private ItemStack createFrameStack(EnumIndustrialFrame frame) {
        ItemStack stack = new ItemStack(this);

        CompoundTag tag = new CompoundTag();
        tag.putInt(FRAME_TAG, frame.ordinal());

        stack.setTag(tag);

        return stack;
    }


    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        EnumIndustrialFrame frame = getFrame(stack);

        if (frame == null) {
            tooltip.add(Component.literal("Invalid Contents"));
        } else {
            tooltip.add(Component.literal(frame.getName()));
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal("Industrial Frame");
    }
}

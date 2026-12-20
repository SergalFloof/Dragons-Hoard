
package dragonshoard.arboretum.apiculture.items;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IHiveFrame;
import dragonshoard.arboretum.core.items.ItemForestry;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ItemIndustrialHiveFrame extends ItemForestry
        implements IHiveFrame {

    private static final String FRAME_TAG = "frame";

    public ItemIndustrialHiveFrame() {
        super(new Properties()
                .stacksTo(1)
                .durability(400));
    }

    @Nullable
    public static EnumIndustrialFrame getFrame(ItemStack stack) {
        CompoundTag tag = stack.getTag();

        if (tag == null || !tag.contains(FRAME_TAG)) {
            return null;
        }

        int frameId = tag.getInt(FRAME_TAG);
        EnumIndustrialFrame[] frames = EnumIndustrialFrame.values();

        if (frameId < 0 || frameId >= frames.length) {
            return null;
        }

        return frames[frameId];
    }

    public static ItemStack createFrameStack(EnumIndustrialFrame frame) {
        ItemStack stack = new ItemStack(
                ItemRegistration.FRAME_INDUSTRIAL.get()
        );

        stack.getOrCreateTag().putInt(FRAME_TAG, frame.ordinal());
        return stack;
    }

    public void addCreativeItems(List<ItemStack> items) {
        for (EnumIndustrialFrame frame : EnumIndustrialFrame.values()) {
            items.add(createFrameStack(frame));
        }
    }

    @Override
    public ItemStack frameUsed(
            IBeeHousing housing,
            ItemStack frame,
            IBee queen,
            int wear
    ) {
        int damage = frame.getDamageValue() + wear;

        if (damage >= frame.getMaxDamage()) {
            return ItemStack.EMPTY;
        }

        frame.setDamageValue(damage);
        return frame;
    }

    @Override
    public IBeeModifier getBeeModifier(ItemStack stack) {
        EnumIndustrialFrame frame = getFrame(stack);
        return frame != null ? frame : EnumIndustrialFrame.EMPTY;
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return EnumIndustrialFrame.EMPTY;
    }

    @Override
    public Component getName(ItemStack stack) {
        EnumIndustrialFrame frame = getFrame(stack);

        return Component.literal(
                frame == null
                        ? "Industrial Frame"
                        : frame.getName()
        );
    }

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

        if (!stack.isDamaged()) {
            tooltip.add(Component.translatable(
                    "item.dragonshoard.arboretum.durability",
                    stack.getMaxDamage()
            ));
        }
    }
}


package dragonshoard.arboretum.farming.models;

import java.util.Locale;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public enum EnumFarmBlockTexture {
    BRICK_STONE(new ItemStack(Blocks.STONE_BRICKS), ChatFormatting.DARK_GRAY),
    BRICK_MOSSY(new ItemStack(Blocks.MOSSY_STONE_BRICKS), ChatFormatting.DARK_GRAY),
    BRICK_CRACKED(new ItemStack(Blocks.CRACKED_STONE_BRICKS), ChatFormatting.DARK_GRAY),
    BRICK(new ItemStack(Blocks.BRICKS), ChatFormatting.GOLD),
    SANDSTONE_SMOOTH(new ItemStack(Blocks.SMOOTH_SANDSTONE), ChatFormatting.YELLOW),
    SANDSTONE_CHISELED(new ItemStack(Blocks.CHISELED_SANDSTONE), ChatFormatting.YELLOW),
    BRICK_NETHER(new ItemStack(Blocks.NETHER_BRICKS), ChatFormatting.DARK_RED),
    BRICK_CHISELED(new ItemStack(Blocks.CHISELED_STONE_BRICKS), ChatFormatting.GOLD),
    QUARTZ(new ItemStack(Blocks.QUARTZ_BLOCK), ChatFormatting.WHITE),
    QUARTZ_CHISELED(new ItemStack(Blocks.CHISELED_QUARTZ_BLOCK), ChatFormatting.WHITE),
    QUARTZ_LINES(new ItemStack(Blocks.QUARTZ_PILLAR), ChatFormatting.WHITE);

    private static final String FARM_BLOCK_TAG = "FarmBlock";

    private final ItemStack base;
    private final ChatFormatting formatting;

    EnumFarmBlockTexture(ItemStack base, ChatFormatting formatting) {
        this.base = base;
        this.formatting = formatting;
    }

    public ChatFormatting getFormatting() {
        return formatting;
    }

    public void saveToCompound(CompoundTag compound) {
        compound.putInt(FARM_BLOCK_TAG, ordinal());
    }

    public String getName() {
        return base.getHoverName().getString();
    }

    public Component getDisplayName() {
        return base.getHoverName().copy().withStyle(formatting);
    }

    public String getUid() {
        return name().toLowerCase(Locale.ROOT);
    }

    public ItemStack getBase() {
        return base.copy();
    }

    public static EnumFarmBlockTexture getFromCompound(@Nullable CompoundTag compound) {
        if (compound != null && compound.contains(FARM_BLOCK_TAG, CompoundTag.TAG_INT)) {
            int ordinal = compound.getInt(FARM_BLOCK_TAG);
            EnumFarmBlockTexture[] values = values();

            if (ordinal >= 0 && ordinal < values.length) {
                return values[ordinal];
            }
        }

        return BRICK_STONE;
    }
}

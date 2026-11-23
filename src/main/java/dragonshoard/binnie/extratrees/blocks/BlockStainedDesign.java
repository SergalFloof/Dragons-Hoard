
package dragonshoard.binnie.extratrees.blocks;

import dragonshoard.binnie.extratrees.carpentry.DesignSystem;
import dragonshoard.binnie.extratrees.carpentry.GlassType;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.design.DesignHelper;
import dragonshoard.forestry.api.design.IDesign;
import dragonshoard.forestry.design.blocks.BlockDesign;
import dragonshoard.forestry.design.blocks.DesignBlock;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemBlockRenderTypes;

public class BlockStainedDesign extends BlockDesign {

    public BlockStainedDesign() {
        super(
                DesignSystem.Glass,
                BlockBehaviour.Properties.of()
                        .strength(0.3F)
                        .sound(SoundType.GLASS)
                        .noOcclusion()
        );
    }

    /**
     * Normal breaking does not drop stained design glass.
     */
    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder) {
        return List.of();
    }

    /**
     * Silk Touch preserves the complete design metadata.
     */
    @Override
    public void playerDestroy(
            Level level,
            Player player,
            BlockPos pos,
            BlockState state,
            @Nullable BlockEntity blockEntity,
            ItemStack tool) {

        super.playerDestroy(
                level,
                player,
                pos,
                state,
                blockEntity,
                tool
        );

        if (level.isClientSide
                || EnchantmentHelper.getItemEnchantmentLevel(
                        Enchantments.SILK_TOUCH,
                        tool
                ) <= 0
                || !(blockEntity instanceof TileEntityMetadata tile)) {
            return;
        }

        int damage = getDroppedMeta(state, tile.getTileMetadata());
        ItemStack drop = TileEntityMetadata.getItemStack(this, damage);

        if (drop.isEmpty()) {
            return;
        }

        Block.popResource(level, pos, drop);
    }

    /**
     * Glass is transparent and should not occlude neighboring faces
     * of the same block.
     */
    @Override
    public boolean skipRendering(
            BlockState state,
            BlockState adjacentState,
            Direction direction) {
        return adjacentState.is(this);
    }

    /**
     * Stained design glass uses the translucent render layer.
     */
    @Override
    public void registerStateMapper() {
        super.registerStateMapper();

        ItemBlockRenderTypes.setRenderLayer(
                this,
                RenderType.translucent()
        );
    }

    @Override
    public ItemStack getCreativeStack(final IDesign design) {
        return DesignHelper.getItemStack(
                this,
                GlassType.get(0),
                GlassType.get(1),
                design
        );
    }

    @Override
    public String getBlockName(final DesignBlock design) {
        return Translator.translateToLocalFormatted(
                "extratrees.block.stainedglass.name",
                design.getDesign().getName()
        );
    }
}

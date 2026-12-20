
package dragonshoard.arboretum.arboriculture.items;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.IToolGrafter;
import dragonshoard.arboretum.core.items.ItemForestryTool;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ItemGrafter extends ItemForestryTool implements IToolGrafter {

    public ItemGrafter(int maxDamage) {
        super(
                ItemStack.EMPTY,
                new Properties()
                        .stacksTo(1)
                        .durability(maxDamage)
        );

        setEfficiencyOnProperMaterial(4.0F);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag) {

        super.appendHoverText(stack, level, tooltip, flag);

        if (!stack.isDamaged()) {
            tooltip.add(Component.translatable(
                    "item.dragonshoard.arboretum.uses",
                    stack.getMaxDamage() + 1
            ));
        }
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(BlockTags.LEAVES)) {
            return 4.0F;
        }

        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        return state.is(BlockTags.LEAVES)
                || super.isCorrectToolForDrops(state);
    }

    @Override
    public boolean mineBlock(
            ItemStack stack,
            Level level,
            BlockState state,
            BlockPos pos,
            net.minecraft.world.entity.LivingEntity entity) {

        return true;
    }

    @Override
    public float getSaplingModifier(
            ItemStack stack,
            Level level,
            Player player,
            BlockPos pos) {

        return 100.0F;
    }
}

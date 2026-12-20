
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.core.ModuleCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class BlockAsh extends Block {

    public static final IntegerProperty AMOUNT =
            IntegerProperty.create("amount", 0, 15);

    private final int startAmount;

    public BlockAsh(int startAmount) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .strength(0.5F)
                .sound(SoundType.SAND)
                .pushReaction(PushReaction.DESTROY));

        this.startAmount = startAmount;

        registerDefaultState(defaultBlockState()
                .setValue(AMOUNT, 0));
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AMOUNT);
    }

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder) {

        List<ItemStack> drops = new ArrayList<>();

        int amount = startAmount + state.getValue(AMOUNT);

        if (amount <= 0) {
            return drops;
        }

        Level level = builder.getLevel();
        RandomSource random = level.random;

        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
        int fortune = tool.isEmpty()
                ? 0
                : EnchantmentHelper.getItemEnchantmentLevel(
                        Enchantments.BLOCK_FORTUNE, tool);

        if (fortune > 0) {
            amount += random.nextInt(fortune + 1);
        }

        drops.add(new ItemStack(Items.CHARCOAL, amount));
        drops.add(new ItemStack(
                ModuleCore.getItems().ash,
                1 + random.nextInt(Math.max(amount / 4, 1))
        ));

        return drops;
    }
}

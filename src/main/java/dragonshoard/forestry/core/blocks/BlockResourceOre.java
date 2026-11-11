
package dragonshoard.forestry.core.blocks;

import java.util.List;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.ModuleCore;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.material.MapColor;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockResourceOre extends Block implements IItemModelRegister {

    private final EnumResourceType resourceType;

    public BlockResourceOre(EnumResourceType resourceType) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(3.0F, 5.0F)
                .sound(SoundType.STONE));

        if (resourceType == null || !resourceType.hasOre()) {
            throw new IllegalArgumentException(
                    "Resource type does not have an ore: " + resourceType
            );
        }

        this.resourceType = resourceType;
    }

    public EnumResourceType getResourceType() {
        return resourceType;
    }

    /**
     * Returns the experience dropped by this ore.
     * Apatite drops between 1 and 4 experience.
     */
    public int getExperienceDrop(RandomSource random) {
        return resourceType == EnumResourceType.APATITE
                ? random.nextInt(4) + 1
                : 0;
    }

    /**
     * Minecraft 1.20.1 Forge experience-drop hook.
     */
    @Override
    public int getExpDrop(
            BlockState state,
            LevelReader level,
            RandomSource randomSource,
            net.minecraft.core.BlockPos pos,
            int fortune,
            int silkTouch
    ) {
        return getExperienceDrop(randomSource);
    }

    /**
     * Handles the special apatite drop and ordinary copper/tin drops.
     */
    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder
    ) {
        if (resourceType == EnumResourceType.APATITE) {
            ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);

            int fortune = tool.isEmpty()
                    ? 0
                    : EnchantmentHelper.getItemEnchantmentLevel(
                            Enchantments.BLOCK_FORTUNE,
                            tool
                    );

            RandomSource random = builder.getLevel().getRandom();

            int fortuneModifier = Math.max(
                    0,
                    random.nextInt(fortune + 2) - 1
            );

            int amount = (2 + random.nextInt(5))
                    * (fortuneModifier + 1);

            return List.of(
                    ModuleCore.getItems().apatite.getItemStack(amount)
            );
        }

        return List.of(new ItemStack(this));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(
                item,
                0,
                "ores/" + resourceType.getName()
        );
    }
}

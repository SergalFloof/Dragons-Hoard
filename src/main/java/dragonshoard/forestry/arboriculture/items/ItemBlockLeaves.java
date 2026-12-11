
package dragonshoard.forestry.arboriculture.items;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.forestry.arboriculture.blocks.BlockDefaultLeaves;
import dragonshoard.forestry.arboriculture.blocks.BlockDefaultLeavesFruit;
import dragonshoard.forestry.arboriculture.genetics.Tree;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.items.ItemBlockForestry;
import dragonshoard.forestry.core.utils.Translator;

public class ItemBlockLeaves
        extends ItemBlockForestry<BlockAbstractLeaves>
        implements IColoredItem {

    public ItemBlockLeaves(BlockAbstractLeaves block) {
        super(block);
    }

    @Override
    public Component getName(ItemStack stack) {
        try {
            // Genetic leaves store the complete tree in their item tag.
            if (stack.hasTag()
                    && stack.getTag().contains("ContainedTree")) {
                Tree tree = new Tree(
                        stack.getTag().getCompound("ContainedTree")
                );

                String unlocalizedName =
                        tree.getGenome().getPrimary().getUnlocalizedName();

                return Component.literal(getDisplayName(unlocalizedName));
            }

            // World-generation leaves store their species in the block
            // variant, represented by the stack's variant value.
            Block block = Block.byItem(stack.getItem());

            if (block instanceof BlockDefaultLeaves leaves) {
                TreeDefinition definition =
                        leaves.getTreeType(stack.getDamageValue());
                return Component.literal(
                        getDisplayName(definition.getUnlocalizedName()));
            }

            if (block instanceof BlockDefaultLeavesFruit leaves) {
                TreeDefinition definition =
                        leaves.getTreeType(stack.getDamageValue()).definition;
                return Component.literal(
                        getDisplayName(definition.getUnlocalizedName(), true));
            }
        } catch (IllegalArgumentException exception) {
            // Fall back to the generic name for invalid or incomplete data.
        }

        return Component.literal(
                Translator.translateToLocal("for.trees.grammar.leaves.type")
        );
    }

    public static String getDisplayName(String unlocalizedSpeciesName) {
        return getDisplayName(unlocalizedSpeciesName, false);
    }

    public static String getDisplayName(
            String unlocalizedSpeciesName,
            boolean fruitLeaves
    ) {
        String customTreeKey =
                "for.trees.custom.leaves."
                        + unlocalizedSpeciesName.replace(
                                "for.trees.species.",
                                ""
                        );

        if (Translator.canTranslateToLocal(customTreeKey)) {
            String customName = Translator.translateToLocal(customTreeKey);
            return fruitLeaves ? customName + " Fruit" : customName;
        }

        String grammar =
                Translator.translateToLocalUnformatted("for.trees.grammar.leaves");

        String localizedName =
                Translator.translateToLocal(unlocalizedSpeciesName);

        String leaves =
                Translator.translateToLocal(
                        "for.trees.grammar.leaves.type"
                );

        String displayName = grammar
                .replace("%SPECIES", localizedName)
                .replace("%TYPE", leaves);

        return fruitLeaves ? displayName + " Fruit" : displayName;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getColorFromItemstack(
            ItemStack stack,
            int tintIndex
    ) {
        if (!stack.hasTag()
                || !stack.getTag().contains("ContainedTree")) {
            return FoliageColor.getDefaultColor();
        }

        try {
            Tree tree = new Tree(
                    stack.getTag().getCompound("ContainedTree")
            );

            if (tintIndex == BlockAbstractLeaves.FRUIT_COLOR_INDEX) {
                // Fruit colour requires the world and position used by
                // the fruit provider. An item stack has neither.
                return 0xFFFFFF;
            }

            Player player = Minecraft.getInstance().player;

            boolean showPollinated =
                    player != null
                            && false; // Item stacks do not store leaf pollination state.

            return tree.getGenome()
                    .getPrimary()
                    .getLeafSpriteProvider()
                    .getColor(showPollinated);

        } catch (IllegalArgumentException exception) {
            return FoliageColor.getDefaultColor();
        }
    }
}

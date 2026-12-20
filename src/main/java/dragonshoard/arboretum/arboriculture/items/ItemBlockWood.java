
package dragonshoard.arboretum.arboriculture.items;

import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;
import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.arboretum.api.arboriculture.IWoodType;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.arboriculture.IWoodTyped;
import dragonshoard.arboretum.core.items.ItemBlockForestry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ItemBlockWood<B extends Block & IWoodTyped>
        extends ItemBlockForestry<B> {

    public ItemBlockWood(B block) {
        super(block);
    }

    @Override
    public Component getName(ItemStack stack) {
        IWoodTyped wood = getBlock();
        int meta = stack.getDamageValue();
        IWoodType woodType = wood.getWoodType(meta);

        String displayName;

        if (woodType instanceof EnumForestryWoodType) {
            String customKey = "tile.for."
                    + wood.getBlockKind()
                    + "."
                    + woodType.getSerializedName()
                    + ".name";

            if (Component.translatable(customKey).getString()
                    .equals(customKey)) {

                String grammar = Component.translatable(
                        "for." + wood.getBlockKind() + ".grammar"
                ).getString();

                String woodName = Component.translatable(
                        "for.trees.woodType."
                                + woodType.getSerializedName()
                ).getString();

                displayName = grammar.replace("%TYPE", woodName);
            } else {
                displayName = Component.translatable(customKey).getString();
            }
        } else if (woodType instanceof EnumVanillaWoodType) {
            displayName = TreeManager.woodAccess
                    .getStack(woodType, wood.getBlockKind(), false)
                    .getHoverName()
                    .getString();
        } else {
            throw new IllegalArgumentException(
                    "Unknown wood type: " + woodType
            );
        }

        if (wood.isFireproof()) {
            displayName = Component.translatable(
                    "tile.for.fireproof",
                    displayName
            ).getString();
        }

        return Component.literal(displayName);
    }

    public int getBurnTime(ItemStack stack) {
        return getBlock().isFireproof() ? 0 : 300;
    }
}

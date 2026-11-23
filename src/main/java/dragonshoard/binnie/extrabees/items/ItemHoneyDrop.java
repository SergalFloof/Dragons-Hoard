
package dragonshoard.binnie.extrabees.items;

import javax.annotation.Nullable;

import dragonshoard.binnie.extrabees.items.types.EnumHoneyDrop;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.utils.ItemStackUtil;

import net.minecraft.world.item.ItemStack;

public class ItemHoneyDrop extends ItemProduct<EnumHoneyDrop>
        implements IColoredItem {

    private static final float RESEARCH_SUITABILITY = 0.5F;
    private static final String BOTANY_UID = "rootFlowers";

    private void setResearchSuitability(
            @Nullable ISpeciesRoot speciesRoot
    ) {
        if (speciesRoot != null) {
            ItemStack researchStack = new ItemStack(this);
            researchStack.setDamageValue(ItemStackUtil.WILDCARD_VALUE);

            speciesRoot.setResearchSuitability(
                    researchStack,
                    RESEARCH_SUITABILITY
            );
        }
    }

    public ItemHoneyDrop() {
        super(EnumHoneyDrop.values());

        setResearchSuitability(BeeManager.beeRoot);
        setResearchSuitability(TreeManager.treeRoot);
        setResearchSuitability(ButterflyManager.butterflyRoot);
        setResearchSuitability(
                AlleleManager.alleleRegistry.getSpeciesRoot(BOTANY_UID)
        );
    }

    @Override
    public int getColorFromItemstack(
            ItemStack itemStack,
            int tintIndex
    ) {
        EnumHoneyDrop drop = get(itemStack);
        return drop.getSpriteColour(tintIndex);
    }
}

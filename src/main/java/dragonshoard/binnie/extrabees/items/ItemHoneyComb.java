
package dragonshoard.binnie.extrabees.items;

import javax.annotation.Nullable;

import dragonshoard.binnie.extrabees.items.types.EnumHoneyComb;
import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.registration.ItemRegistration;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemHoneyComb extends ItemProduct<EnumHoneyComb>
        implements IColoredItem {

    private static final float RESEARCH_SUITABILITY = 0.4f;
    private static final String BOTANY_UID = "rootFlowers";

    private void setResearchSuitability(
            @Nullable final ISpeciesRoot speciesRoot) {
        if (speciesRoot != null) {
            ItemStack researchStack = new ItemStack(this);
            researchStack.setDamageValue(ItemStackUtil.WILDCARD_VALUE);

            speciesRoot.setResearchSuitability(
                    researchStack,
                    RESEARCH_SUITABILITY
            );
        }
    }

    public ItemHoneyComb() {
        super(EnumHoneyComb.values());

        setResearchSuitability(BeeManager.beeRoot);
        setResearchSuitability(TreeManager.treeRoot);
        setResearchSuitability(ButterflyManager.butterflyRoot);

        if (AlleleManager.alleleRegistry != null) {
            setResearchSuitability(
                    AlleleManager.alleleRegistry.getSpeciesRoot(BOTANY_UID)
            );
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getColorFromItemstack(
            final ItemStack stack,
            final int tintIndex) {
        EnumHoneyComb honeyComb = get(stack);
        return honeyComb.getSpriteColour(tintIndex);
    }

    public static boolean isInvalidComb(final ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }

        if (stack.getItem() != ModuleCore.comb) {
            return false;
        }

        EnumHoneyComb honeyComb = EnumHoneyComb.get(stack);
        return !honeyComb.isActive();
    }

    public enum VanillaComb {
        HONEY,
        COCOA,
        SIMMERING,
        STRINGY,
        FROZEN,
        DRIPPING,
        SILKY,
        PARCHED,
        MYSTERIOUS,
        IRRADIATED,
        POWDERY,
        REDDENED,
        DARKENED,
        OMEGA,
        WHEATEN,
        MOSSY,
        QUARTZ;

    	public ItemStack get() {
    	    ItemStack stack = new ItemStack(
    	            ItemRegistration.BEE_COMBS.get()
    	    );
    	    stack.setDamageValue(this.ordinal());
    	    return stack;
    	}
    }
}


package dragonshoard.forestry.apiculture.items;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.items.ItemForestry;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.registration.ItemRegistration;

public class ItemHoneyComb extends ItemForestry implements IColoredItem {
	

    private static final float RESEARCH_SUITABILITY = 0.4f;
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

    public void registerResearchSuitability() {
        setResearchSuitability(BeeManager.beeRoot);
        setResearchSuitability(TreeManager.treeRoot);
        setResearchSuitability(ButterflyManager.butterflyRoot);

        if (AlleleManager.alleleRegistry != null) {
            setResearchSuitability(
                    AlleleManager.alleleRegistry.getSpeciesRoot(BOTANY_UID)
            );
        }
    }

    public ItemHoneyComb() {
        super();
    }


    @Override
    public String getDescriptionId(ItemStack stack) {
        EnumHoneyComb honeyComb =
                EnumHoneyComb.get(stack.getDamageValue());

        return super.getDescriptionId(stack) + "." + honeyComb.name;
    }

    private static EnumHoneyComb getRandomCombType(
            Random random,
            boolean includeSecret
    ) {
        List<EnumHoneyComb> validCombs =
                new ArrayList<>(EnumHoneyComb.VALUES.length);

        for (EnumHoneyComb honeyComb : EnumHoneyComb.VALUES) {
        	if (honeyComb.isActive()
        	        && (!honeyComb.isSecret() || includeSecret)) {
                validCombs.add(honeyComb);
            }
        }

        if (validCombs.isEmpty()) {
            return null;
        }

        return validCombs.get(random.nextInt(validCombs.size()));
    }

    public ItemStack getRandomComb(
            int amount,
            Random random,
            boolean includeSecret
    ) {
        EnumHoneyComb honeyComb =
                getRandomCombType(random, includeSecret);

        if (honeyComb == null) {
            return ItemStack.EMPTY;
        }

        return get(honeyComb, amount);
    }

    public ItemStack get(EnumHoneyComb honeyComb, int amount) {
        ItemStack stack = new ItemStack(this, amount);
        stack.setDamageValue(honeyComb.ordinal());
        return stack;
    }

    @Override
    public int getColorFromItemstack(
            ItemStack itemstack,
            int tintIndex
    ) {
        EnumHoneyComb honeyComb =
                EnumHoneyComb.get(itemstack.getDamageValue());

        if (tintIndex == 0) {
            return honeyComb.primaryColor;
        }

        if (tintIndex == 1) {
            return honeyComb.secondaryColor;
        }

        return 0xFFFFFF;
    }
    
    public static boolean isInvalidComb(ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }

        if (stack.getItem() != ItemRegistration.BEE_COMBS.get()) {
            return false;
        }

        EnumHoneyComb honeyComb =
                EnumHoneyComb.get(stack.getDamageValue());

        return !honeyComb.isActive();
    }
}

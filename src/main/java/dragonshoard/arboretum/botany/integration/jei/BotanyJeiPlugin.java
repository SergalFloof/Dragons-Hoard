package dragonshoard.arboretum.botany.integration.jei;


import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.botany.genetics.Flower;
import dragonshoard.arboretum.botany.modules.ModuleFlowers;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.modules.BotanyModuleUIDs;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.ISubtypeRegistration;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public class BotanyJeiPlugin implements IModPlugin {

	@Override
	public ResourceLocation getPluginUid() {
	    return new ResourceLocation(Constants.MOD_ID, "botany");
	}

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.BOTANY_MOD_ID,
                BotanyModuleUIDs.FLOWERS
        )) {
            registration.registerSubtypeInterpreter(
                    ModuleFlowers.flowerItem,
                    (IIngredientSubtypeInterpreter<ItemStack>)
                            (ItemStack itemStack, UidContext context) -> {
                                CompoundTag tag = itemStack.getTag();

                                if (tag == null) {
                                    return ModuleFlowers.flowerItem.getDescriptionId();
                                }

                                IFlower flower = new Flower(tag);
                                return flower.getGenome()
                                        .getPrimary()
                                        .getAlleleName();
                            }
            );
        }
    }
}
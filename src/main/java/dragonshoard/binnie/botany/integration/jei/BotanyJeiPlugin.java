package dragonshoard.binnie.botany.integration.jei;

import dragonshoard.binnie.botany.api.genetics.IFlower;
import dragonshoard.binnie.botany.genetics.Flower;
import dragonshoard.binnie.botany.modules.ModuleFlowers;
import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.api.core.ForestryAPI;
import mezz.jei.api.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

@JEIPlugin
public class BotanyJeiPlugin implements IModPlugin {

    @Override
    public void registerItemSubtypes(ISubtypeRegistry subtypeRegistry) {
        if (ForestryAPI.moduleManager.isModuleEnabled(Constants.BOTANY_MOD_ID, BotanyModuleUIDs.FLOWERS)) {
            subtypeRegistry.registerSubtypeInterpreter(ModuleFlowers.flowerItem, (ItemStack itemStack) -> {
                NBTTagCompound tagCompound = itemStack.getTagCompound();
                if (tagCompound == null) {
                    return ModuleFlowers.flowerItem.getTranslationKey();
                }
                IFlower flower = new Flower(tagCompound);
                return flower.getGenome().getPrimary().getAlleleName();
            });
        }
    }
}

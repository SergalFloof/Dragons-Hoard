package dragonshoard.binnie.core.proxy;

import dragonshoard.binnie.core.AbstractMod;
import dragonshoard.binnie.core.IInitializable;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;

public interface IProxyCore extends IInitializable {

    void setMod(AbstractMod mod);

    Item registerItem(Item item);

    Block registerBlock(Block block);

    <B extends Block> void registerBlock(B block, BlockItem blockItem);

    void registerModels();

    void registerItemAndBlockColors();
}
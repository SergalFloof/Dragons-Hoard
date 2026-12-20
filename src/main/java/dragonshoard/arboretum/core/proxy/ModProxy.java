package dragonshoard.arboretum.core.proxy;

import dragonshoard.arboretum.core.gui.IGUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModProxy implements IModProxy {

    public ModProxy() {
    }

    @Override
    public Item registerItem(final Item item) {
        // Registration is handled by the mod's registry system.
        return item;
    }

    @Override
    public Block registerBlock(final Block block) {
        // Registration is handled by the mod's registry system.
        return block;
    }

    @Override
    public <B extends Block> void registerBlock(
            final B block,
            final BlockItem blockItem
    ) {
        registerBlock(block);
        registerItem(blockItem);
    }

    @Override
    public void registerModels() {
    }

    @Override
    public void registerItemAndBlockColors() {
    }

    @Override
    public void openGui(
            final IGUID id,
            final Player player,
            final BlockPos pos
    ) {
        throw new UnsupportedOperationException(
                "GUI opening is handled by the registered menu system."
        );
    }

    @Override
    public void preInit() {
    }

    @Override
    public void init() {
    }

    @Override
    public void postInit() {
    }
}
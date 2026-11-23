
package dragonshoard.forestry.core.proxy;

import javax.annotation.Nullable;

import com.google.common.base.Preconditions;

import dragonshoard.forestry.core.AbstractMod;
import dragonshoard.forestry.core.gui.IBinnieGUID;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModProxy implements IModProxy {

    @Nullable
    private AbstractMod mod;

    public ModProxy() {
    }

    private AbstractMod getMod() {
        Preconditions.checkState(
                mod != null,
                "Mod has not been set"
        );

        return mod;
    }

    @Override
    public void setMod(final AbstractMod mod) {
        this.mod = mod;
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
            final IBinnieGUID id,
            final Player player,
            final BlockPos pos
    ) {
        if (getMod().getProxy() instanceof IProxy proxy) {
            proxy.openGui(
                    getMod(),
                    id.ordinal(),
                    player,
                    pos
            );
            return;
        }

        throw new IllegalStateException(
                "The mod proxy does not support GUI opening."
        );
    }

    public void registerModel(
            final Item item,
            final int meta,
            final net.minecraft.client.resources.model.ModelResourceLocation modelResourceLocation
    ) {
        // Model registration is handled by the client model system.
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


package dragonshoard.arboretum.storage.items;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.storage.EnumBackpackType;
import dragonshoard.arboretum.api.storage.IBackpackDefinition;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiHandler;
import dragonshoard.arboretum.core.gui.GuiNaturalistInventory;
import dragonshoard.arboretum.storage.gui.ContainerNaturalistBackpack;
import dragonshoard.arboretum.storage.inventory.ItemInventoryBackpackPaged;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class ItemBackpackNaturalist extends ItemBackpack {

    private final ISpeciesRoot speciesRoot;

    public ItemBackpackNaturalist(
            ISpeciesRoot speciesRoot,
            IBackpackDefinition definition
    ) {
        super(definition, EnumBackpackType.NATURALIST);
        this.speciesRoot = speciesRoot;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            net.minecraft.world.level.Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack heldItem = player.getItemInHand(hand);

        if (!level.isClientSide) {
            GuiHandler.openGui(player, this, 0);
        }

        return InteractionResultHolder.sidedSuccess(
                heldItem,
                level.isClientSide
        );
    }

    @Override
    @Nullable
    public Screen getGui(Player player, ItemStack heldItem, int page) {
        ItemInventoryBackpackPaged inventory =
                new ItemInventoryBackpackPaged(
                        player,
                        Constants.SLOTS_BACKPACK_APIARIST,
                        heldItem,
                        this
                );

        ContainerNaturalistBackpack container =
                new ContainerNaturalistBackpack(
                        0,
                        player.getInventory(),
                        inventory,
                        page
                );

        return new GuiNaturalistInventory(
                speciesRoot,
                player,
                container,
                page,
                5
        );
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(
            Player player,
            ItemStack heldItem,
            int page
    ) {
        ItemInventoryBackpackPaged inventory =
                new ItemInventoryBackpackPaged(
                        player,
                        Constants.SLOTS_BACKPACK_APIARIST,
                        heldItem,
                        this
                );

        return new ContainerNaturalistBackpack(
                0,
                player.getInventory(),
                inventory,
                page
        );
    }
}

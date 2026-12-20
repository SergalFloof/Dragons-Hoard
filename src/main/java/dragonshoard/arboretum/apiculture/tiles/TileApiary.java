
package dragonshoard.arboretum.apiculture.tiles;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.IBeeHousingInventory;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IHiveFrame;
import dragonshoard.arboretum.apiculture.ApiaryBeeListener;
import dragonshoard.arboretum.apiculture.ApiaryBeeModifier;
import dragonshoard.arboretum.apiculture.IApiary;
import dragonshoard.arboretum.apiculture.gui.ContainerBeeHousing;
import dragonshoard.arboretum.apiculture.gui.GuiBeeHousing;
import dragonshoard.arboretum.apiculture.inventory.IApiaryInventory;
import dragonshoard.arboretum.apiculture.inventory.InventoryApiary;
import dragonshoard.arboretum.registration.MenuRegistry;

public class TileApiary extends TileBeeHousingBase implements IApiary {

    private final IBeeModifier beeModifier = new ApiaryBeeModifier();
    private final IBeeListener beeListener = new ApiaryBeeListener(this);
    private final InventoryApiary inventory = new InventoryApiary();

    public TileApiary(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, "apiary");
        setInternalInventory(inventory);
    }

    @Override
    public IBeeHousingInventory getBeeInventory() {
        return inventory;
    }

    @Override
    public IApiaryInventory getApiaryInventory() {
        return inventory;
    }

    @Override
    public Collection<IBeeModifier> getBeeModifiers() {
        List<IBeeModifier> beeModifiers = new ArrayList<>();

        beeModifiers.add(beeModifier);

        for (Tuple<IHiveFrame, ItemStack> frame : inventory.getFrames()) {
            IHiveFrame hiveFrame = frame.getA();
            ItemStack stack = frame.getB();

            beeModifiers.add(hiveFrame.getBeeModifier(stack));
        }

        return beeModifiers;
    }

    @Override
    public Iterable<IBeeListener> getBeeListeners() {
        return Collections.singleton(beeListener);
    }

    @Override
    @Nullable
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        Inventory playerInventory = player.getInventory();

        ContainerBeeHousing container = new ContainerBeeHousing(
                null,
                -1,
                playerInventory,
                this,
                true
        );

        return new GuiBeeHousing<>(
                this,
                container,
                playerInventory,
                Component.translatable(getUnlocalizedTitle()),
                GuiBeeHousing.Icon.APIARY
        );
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(Player player, int containerId, int data) {
        return new ContainerBeeHousing(
                MenuRegistry.APIARY.get(),
                containerId,
                player.getInventory(),
                this,
                true
        );
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerBeeHousing(
                null,
                -1,
                player.getInventory(),
                this,
                true
        );
    }
}

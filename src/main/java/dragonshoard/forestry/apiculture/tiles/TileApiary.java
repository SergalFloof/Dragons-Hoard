
package forestry.apiculture.tiles;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import forestry.api.apiculture.IBeeHousingInventory;
import forestry.api.apiculture.IBeeListener;
import forestry.api.apiculture.IBeeModifier;
import forestry.api.apiculture.IHiveFrame;
import forestry.apiculture.ApiaryBeeListener;
import forestry.apiculture.ApiaryBeeModifier;
import forestry.apiculture.IApiary;
import forestry.apiculture.gui.ContainerBeeHousing;
import forestry.apiculture.gui.GuiBeeHousing;
import forestry.apiculture.inventory.IApiaryInventory;
import forestry.apiculture.inventory.InventoryApiary;
import forestry.registration.MenuRegistry;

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

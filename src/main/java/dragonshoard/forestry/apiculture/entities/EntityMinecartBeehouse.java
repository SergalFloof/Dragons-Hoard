package dragonshoard.forestry.apiculture.entities;

import java.util.Collections;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.apiculture.DefaultBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeHousingInventory;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.apiculture.BeehouseBeeModifier;
import dragonshoard.forestry.apiculture.InventoryBeeHousing;
import dragonshoard.forestry.apiculture.ModuleApiculture;
import dragonshoard.forestry.apiculture.gui.ContainerMinecartBeehouse;
import dragonshoard.forestry.apiculture.gui.GuiBeeHousing;
import dragonshoard.forestry.apiculture.items.ItemMinecartBeehouse;
import dragonshoard.forestry.core.inventory.IInventoryAdapter;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;

public class EntityMinecartBeehouse extends EntityMinecartBeeHousingBase {

    private static final IBeeModifier beeModifier = new BeehouseBeeModifier();
    private static final IBeeListener beeListener = new DefaultBeeListener();

    private final InventoryBeeHousing beeInventory = new InventoryBeeHousing(9);

    public EntityMinecartBeehouse(EntityType<?> entityType, Level level) {
        super(entityType, level);
        beeInventory.disableAutomation();
    }

    @Override
    public String getHintKey() {
        return "bee.house";
    }

    @Override
    public BlockState getDisplayTile() {
        return BlockRegistration.BEE_HOUSE.get().defaultBlockState();
    }

    @Override
    public ItemStack getCartItem() {
        return ((ItemMinecartBeehouse) ItemRegistration.BEEHOUSE_MINECART.get())
                .getApiaryMinecart();
    }

    /* IBeeHousing */

    @Override
    public Iterable<IBeeModifier> getBeeModifiers() {
        return Collections.singleton(beeModifier);
    }

    @Override
    public Iterable<IBeeListener> getBeeListeners() {
        return Collections.singleton(beeListener);
    }

    @Override
    public IBeeHousingInventory getBeeInventory() {
        return beeInventory;
    }

    @Override
    protected IInventoryAdapter getInternalInventory() {
        return beeInventory;
    }

    @Override
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        ContainerMinecartBeehouse container =
                new ContainerMinecartBeehouse(player.getInventory(), this, false);

        return new GuiBeeHousing<>(
                this,
                container,
                player.getInventory(),
                getName(),
                GuiBeeHousing.Icon.BEE_HOUSE
        );
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerMinecartBeehouse(
                player.getInventory(),
                this,
                false
        );
    }
    
    @Override
    public Level getWorldObj() {
        return level();
    }

    @Override
    public AbstractContainerMenu createMenu(
            int containerId,
            Inventory inventory,
            Player player
    ) {
        return getContainer(player, containerId);
    }

    @Override
    public Item getDropItem() {
        return getCartItem().getItem();
    }
}
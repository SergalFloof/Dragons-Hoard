package forestry.apiculture.entities;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import forestry.api.apiculture.IBeeHousingInventory;
import forestry.api.apiculture.IBeeListener;
import forestry.api.apiculture.IBeeModifier;
import forestry.api.apiculture.IHiveFrame;
import forestry.apiculture.ApiaryBeeListener;
import forestry.apiculture.ApiaryBeeModifier;
import forestry.apiculture.IApiary;
import forestry.apiculture.ModuleApiculture;
import forestry.apiculture.gui.ContainerMinecartBeehouse;
import forestry.apiculture.gui.GuiBeeHousing;
import forestry.apiculture.inventory.IApiaryInventory;
import forestry.apiculture.inventory.InventoryApiary;
import forestry.apiculture.items.ItemMinecartBeehouse;
import forestry.core.inventory.IInventoryAdapter;
import forestry.registration.BlockRegistration;
import forestry.registration.ItemRegistration;

public class EntityMinecartApiary
        extends EntityMinecartBeeHousingBase
        implements IApiary {

    private static final IBeeModifier BEE_MODIFIER =
            new ApiaryBeeModifier();

    private final IBeeListener beeListener =
            new ApiaryBeeListener(this);

    private final InventoryApiary inventory =
            new InventoryApiary();

    public EntityMinecartApiary(
            EntityType<?> entityType,
            Level level
    ) {
        super(entityType, level);
    }

    @Override
    public String getHintKey() {
        return "apiary";
    }

    @Override
    protected IInventoryAdapter getInternalInventory() {
        return inventory;
    }

    @Override
    public IApiaryInventory getApiaryInventory() {
        return inventory;
    }

    @Override
    public IBeeHousingInventory getBeeInventory() {
        return inventory;
    }

    @Override
    public BlockState getDisplayTile() {
        return BlockRegistration.APIARY.get().defaultBlockState();
    }

    @Override
    public ItemStack getCartItem() {
        return ((ItemMinecartBeehouse) ItemRegistration.BEEHOUSE_MINECART.get())
                .getApiaryMinecart();
    }

    @Override
    public Collection<IBeeModifier> getBeeModifiers() {
        List<IBeeModifier> beeModifiers = new ArrayList<>();

        beeModifiers.add(BEE_MODIFIER);

        for (var frame : inventory.getFrames()) {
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
    public AbstractContainerScreen<?> getGui(
            Player player,
            int data
    ) {
        Inventory playerInventory = player.getInventory();

        ContainerMinecartBeehouse container =
                new ContainerMinecartBeehouse(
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
    public AbstractContainerMenu getContainer(
            Player player,
            int data
    ) {
        return new ContainerMinecartBeehouse(
                player.getInventory(),
                this,
                true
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
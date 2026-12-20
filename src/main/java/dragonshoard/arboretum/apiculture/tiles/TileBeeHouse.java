package dragonshoard.arboretum.apiculture.tiles;

import java.util.Collections;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.DefaultBeeListener;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IBeeHousingInventory;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.apiculture.BeehouseBeeModifier;
import dragonshoard.arboretum.apiculture.InventoryBeeHousing;
import dragonshoard.arboretum.apiculture.genetics.BeeDefinition;
import dragonshoard.arboretum.apiculture.gui.ContainerBeeHousing;
import dragonshoard.arboretum.apiculture.gui.GuiBeeHousing;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.registration.MenuRegistry;
import dragonshoard.arboretum.registration.VillagerRegistration;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileBeeHouse extends TileBeeHousingBase {

    private static final IBeeModifier BEE_MODIFIER =
            new BeehouseBeeModifier();

    private final IBeeListener beeListener;
    private final InventoryBeeHousing beeInventory;

    private boolean villageStockChecked;
    private int villageStockCheckTicks;

    public TileBeeHouse(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state, "bee.house");

        this.beeListener = new DefaultBeeListener();

        this.beeInventory = new InventoryBeeHousing(12);
        this.beeInventory.disableAutomation();

        setInternalInventory(this.beeInventory);
    }


    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("ApiaristVillageStockChecked", villageStockChecked);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        villageStockChecked = tag.getBoolean("ApiaristVillageStockChecked");
    }

    @Override
    protected void updateServerSide() {
        if (!villageStockChecked && ++villageStockCheckTicks >= 20) {
            villageStockCheckTicks = 0;

            if (level != null
                    && !level.getEntitiesOfClass(
                            Villager.class,
                            new AABB(worldPosition).inflate(16.0D),
                            villager -> villager.getVillagerData().getProfession()
                                    == VillagerRegistration.APIARIST.get()
                    ).isEmpty()) {

                villageStockChecked = true;

                if (beeInventory.getQueen().isEmpty()
                        && beeInventory.getDrone().isEmpty()) {
                    BeeDefinition[] villageBees = {
                            BeeDefinition.FOREST,
                            BeeDefinition.MEADOWS,
                            BeeDefinition.MODEST,
                            BeeDefinition.WINTRY,
                            BeeDefinition.TROPICAL,
                            BeeDefinition.MARSHY
                    };

                    BeeDefinition selectedBee = villageBees[
                            level.random.nextInt(villageBees.length)
                    ];

                    beeInventory.setQueen(
                            selectedBee.getMemberStack(EnumBeeType.PRINCESS)
                    );
                    beeInventory.setDrone(
                            selectedBee.getMemberStack(EnumBeeType.DRONE)
                    );
                    setChanged();
                }

                initializeVillageChestLoot();
            }
        }

        super.updateServerSide();
    }


    private void initializeVillageChestLoot() {
        BlockPos nearestChestPos = null;
        double nearestChestDistance = Double.MAX_VALUE;

        for (int x = -8; x <= 8; x++) {
            for (int y = -4; y <= 4; y++) {
                for (int z = -8; z <= 8; z++) {
                    BlockPos chestPos = worldPosition.offset(x, y, z);
                    if (!level.hasChunkAt(chestPos)) {
                        continue;
                    }

                    if (!(level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) {
                        continue;
                    }

                    CompoundTag chestData = chest.saveWithoutMetadata();
                    String lootTable = chestData.getString("LootTable");

                    if (Constants.VILLAGE_NATURALIST_LOOT_KEY.toString().equals(lootTable)) {
                        return;
                    }

                    if (!chestData.contains("LootTable")) {

                        double distance = chestPos.distSqr(worldPosition);
                        if (distance < nearestChestDistance) {
                            nearestChestDistance = distance;
                            nearestChestPos = chestPos;
                        }
                    }
                }
            }
        }

        if (nearestChestPos != null
                && level.getBlockEntity(nearestChestPos) instanceof ChestBlockEntity chest
                && !chest.saveWithoutMetadata().contains("LootTable")) {
            chest.setLootTable(
                    Constants.VILLAGE_NATURALIST_LOOT_KEY,
                    level.random.nextLong()
            );
            chest.setChanged();
        }
    }

    @Override
    public IBeeHousingInventory getBeeInventory() {
        return this.beeInventory;
    }

    @Override
    public Iterable<IBeeModifier> getBeeModifiers() {
        return Collections.singleton(BEE_MODIFIER);
    }

    @Override
    public Iterable<IBeeListener> getBeeListeners() {
        return Collections.singleton(this.beeListener);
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
                false
        );

        return new GuiBeeHousing<>(
                this,
                container,
                playerInventory,
                Component.translatable(getUnlocalizedTitle()),
                GuiBeeHousing.Icon.BEE_HOUSE
        );
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(Player player, int containerId, int data) {
        return new ContainerBeeHousing(
                MenuRegistry.BEE_HOUSE.get(),
                containerId,
                player.getInventory(),
                this,
                false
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
                false
        );
    }
}
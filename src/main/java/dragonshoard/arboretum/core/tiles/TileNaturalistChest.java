package dragonshoard.arboretum.core.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.gui.ContainerNaturalistInventory;
import dragonshoard.arboretum.core.gui.GuiNaturalistInventory;
import dragonshoard.arboretum.core.gui.IPagedInventory;
import dragonshoard.arboretum.core.inventory.InventoryNaturalistChest;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class TileNaturalistChest extends TileBase implements IPagedInventory {
    private static final float LID_ANGLE_VARIATION_PER_TICK = 0.1F;

    public static final AABB CHEST_BOUNDING_BOX =
            new AABB(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);

    private final ISpeciesRoot speciesRoot;
    public float lidAngle;
    public float prevLidAngle;
    private int numPlayersUsing;

    protected TileNaturalistChest(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            ISpeciesRoot speciesRoot
    ) {
        super(type, pos, state);
        this.speciesRoot = speciesRoot;
        setInternalInventory(new InventoryNaturalistChest(this, speciesRoot));
    }

    public ISpeciesRoot getSpeciesRoot() {
        return speciesRoot;
    }

    @Override
    public AbstractContainerScreen<?> getGui(Player player, int page) {
        ContainerNaturalistInventory container =
                new ContainerNaturalistInventory(
                        -1,
                        player.getInventory(),
                        player,
                        this,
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
    public AbstractContainerMenu getContainer(Player player, int page) {
        return new ContainerNaturalistInventory(
                -1,
                player.getInventory(),
                player,
                this,
                page
        );
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int containerId, int data) {
        return new ContainerNaturalistInventory(
                MenuRegistry.NATURALIST_CHEST.get(),
                containerId,
                player.getInventory(),
                player,
                this,
                data
        );
    }

    public void increaseNumPlayersUsing() {
        numPlayersUsing++;
        setNeedsNetworkUpdate();
    }

    public void decreaseNumPlayersUsing() {
        numPlayersUsing = Math.max(0, numPlayersUsing - 1);
        setNeedsNetworkUpdate();
    }

    @Override
    protected void updateClientSide() {
        updates();
    }

    @Override
    protected void updateServerSide() {
        updates();
    }

    private void updates() {
        prevLidAngle = lidAngle;

        if (numPlayersUsing > 0 && lidAngle == 0.0F) {
        	playLidSound(SoundEvents.CHEST_OPEN);
        }

        if ((numPlayersUsing == 0 && lidAngle > 0.0F)
                || (numPlayersUsing > 0 && lidAngle < 1.0F)) {
            float oldAngle = lidAngle;

            if (numPlayersUsing > 0) {
                lidAngle += LID_ANGLE_VARIATION_PER_TICK;
            } else {
                lidAngle -= LID_ANGLE_VARIATION_PER_TICK;
            }

            lidAngle = Math.max(Math.min(lidAngle, 1.0F), 0.0F);

            if (lidAngle < 0.5F && oldAngle >= 0.5F) {
            	playLidSound(SoundEvents.CHEST_CLOSE);
            }
        }
    }

    private void playLidSound(SoundEvent sound) {
        Level level = getLevel();
        if (level != null) {
            level.playSound(
                    null,
                    getBlockPos(),
                    sound,
                    SoundSource.BLOCKS,
                    0.5F,
                    level.random.nextFloat() * 0.1F + 0.9F
            );
        }
    }

    @Override
    public void flipPage(Player player, short page) {
        // The GUI-opening call must be migrated to the current menu-opening system.
    }
}
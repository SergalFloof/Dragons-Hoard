package dragonshoard.misc.tank.menu;

import dragonshoard.DragonsHoard;
import dragonshoard.misc.tank.container.ContainerTank;
import dragonshoard.misc.tank.tile.TileTank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class TankMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, DragonsHoard.MOD_ID);

    public static final RegistryObject<MenuType<ContainerTank>> TANK =
            MENUS.register(
                    "tank",
                    () -> IForgeMenuType.create(TankMenus::createTank)
            );

    private static ContainerTank createTank(
            int containerId,
            Inventory playerInventory,
            FriendlyByteBuf buffer
    ) {
        BlockPos pos = buffer.readBlockPos();
        BlockEntity blockEntity =
                playerInventory.player.level().getBlockEntity(pos);

        if (!(blockEntity instanceof TileTank tank)) {
            throw new IllegalStateException("Expected a Tank at " + pos);
        }

        return new ContainerTank(containerId, playerInventory.player, tank);
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    private TankMenus() {
    }
}

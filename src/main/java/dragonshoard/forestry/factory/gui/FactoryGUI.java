
package dragonshoard.forestry.factory.gui;

import dragonshoard.forestry.core.gui.IGUID;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.design.gui.WindowDesigner;
import dragonshoard.forestry.factory.machines.brewery.window.WindowBrewery;
import dragonshoard.forestry.factory.machines.distillery.window.WindowDistillery;
import dragonshoard.forestry.factory.machines.fruitpress.window.WindowPress;
import dragonshoard.forestry.factory.machines.lumbermill.window.WindowLumbermill;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

public enum FactoryGUI implements IGUID {
    WOODWORKER,
    LUMBERMILL,
    PRESS,
    BREWERY,
    DISTILLERY;

    @Override
    @Nullable
    public Window getWindow(
            Player player,
            Level world,
            int x,
            int y,
            int z,
            Dist side
    ) {
        BlockEntity blockEntity =
                world.getBlockEntity(new BlockPos(x, y, z));

        Container inventory = blockEntity instanceof Container container
                ? container
                : null;

        return switch (this) {
            case WOODWORKER ->
                    WindowDesigner.create(player, inventory, side);
            case LUMBERMILL ->
                    WindowLumbermill.create(player, inventory, side);
            case PRESS ->
                    WindowPress.create(player, inventory, side);
            case BREWERY ->
                    WindowBrewery.create(player, inventory, side);
            case DISTILLERY ->
                    WindowDistillery.create(player, inventory, side);
        };
    }
}

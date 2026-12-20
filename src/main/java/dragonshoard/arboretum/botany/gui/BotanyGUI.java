package dragonshoard.arboretum.botany.gui;


import dragonshoard.arboretum.core.gui.IGUID;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.design.gui.WindowDesigner;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.Container;

import net.minecraftforge.api.distmarker.Dist;

public enum BotanyGUI implements IGUID {
    TILEWORKER;

    @Override
    public Window getWindow(
            Player player,
            Level level,
            int x,
            int y,
            int z,
            Dist side
    ) {
        BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));

        Container inventory = null;
        if (blockEntity instanceof Container container) {
            inventory = container;
        }

        return WindowDesigner.create(player, inventory, side);
    }
}
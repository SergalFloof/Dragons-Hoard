package dragonshoard.forestry.botany.gui;


import dragonshoard.forestry.botany.gui.database.WindowBotanistDatabase;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.design.gui.WindowDesigner;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.Container;

import net.minecraftforge.api.distmarker.Dist;

public enum BotanyGUI implements IBinnieGUID {
    DATABASE,
    DATABASE_MASTER,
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
        Window window = null;

        BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));

        Container inventory = null;
        if (blockEntity instanceof Container container) {
            inventory = container;
        }

        switch (this) {
            case DATABASE:
            case DATABASE_MASTER:
                window = WindowBotanistDatabase.create(
                        player,
                        side,
                        this != DATABASE
                );
                break;

            case TILEWORKER:
                window = WindowDesigner.create(player, inventory, side);
                break;
        }

        return window;
    }
}
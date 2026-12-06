
package dragonshoard.binnie.extratrees.gui;

import dragonshoard.binnie.extratrees.gui.database.WindowArboristDatabase;
import dragonshoard.binnie.extratrees.gui.WindowSetSquare;
import dragonshoard.binnie.extratrees.kitchen.craftgui.WindowBottleRack;
import dragonshoard.binnie.extratrees.machines.brewery.window.WindowBrewery;
import dragonshoard.binnie.extratrees.machines.distillery.window.WindowDistillery;
import dragonshoard.binnie.extratrees.machines.fruitpress.window.WindowPress;
import dragonshoard.binnie.extratrees.machines.lumbermill.window.WindowLumbermill;

import dragonshoard.forestry.core.gui.IGUID;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.design.gui.WindowDesigner;
import dragonshoard.forestry.lepidopterology.genetics.gui.database.WindowLepidopteristDatabase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

public enum ExtraTreesGUID implements IGUID {
    DATABASE,
    WOODWORKER,
    LUMBERMILL,
    DATABASE_MASTER,
    INCUBATOR,
    MOTH_DATABASE,
    MOTH_DATABASE_MASTER,
    PRESS,
    BREWERY,
    DISTILLERY,
    KITCHEN_BOTTLE_RACK,
    INFUSER,
    SET_SQUARE;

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
        Window window = null;

        BlockEntity blockEntity =
                world.getBlockEntity(new BlockPos(x, y, z));

        Container inventory = blockEntity instanceof Container container
                ? container
                : null;

        switch (this) {
            case DATABASE:
            case DATABASE_MASTER:
                window = WindowArboristDatabase.create(
                        player,
                        side,
                        this != DATABASE
                );
                break;

            case WOODWORKER:
                window = WindowDesigner.create(
                        player,
                        inventory,
                        side
                );
                break;

            case LUMBERMILL:
                window = WindowLumbermill.create(
                        player,
                        inventory,
                        side
                );
                break;

            case KITCHEN_BOTTLE_RACK:
                window = WindowBottleRack.create(
                        player,
                        inventory,
                        side
                );
                break;

            case PRESS:
                window = WindowPress.create(
                        player,
                        inventory,
                        side
                );
                break;

            case BREWERY:
                window = WindowBrewery.create(
                        player,
                        inventory,
                        side
                );
                break;

            case DISTILLERY:
                window = WindowDistillery.create(
                        player,
                        inventory,
                        side
                );
                break;

            case MOTH_DATABASE:
            case MOTH_DATABASE_MASTER:
                window = WindowLepidopteristDatabase.create(
                        player,
                        side,
                        this != MOTH_DATABASE
                );
                break;

            case SET_SQUARE:
                window = WindowSetSquare.create(
                        player,
                        world,
                        x,
                        y,
                        z,
                        side
                );
                break;

            default:
                break;
        }

        return window;
    }
}

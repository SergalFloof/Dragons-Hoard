package dragonshoard.core.statements;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.ITriggerExternal;
import dragonshoard.api.tiles.IHasWork;
import dragonshoard.api.tiles.TilesAPI;
import dragonshoard.core.client.BCCoreSprites;
import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.util.LocaleUtil;


public class TriggerMachine extends BCStatement implements ITriggerExternal {

    public final boolean active;

    public TriggerMachine(boolean active) {
        super(
            "buildcraft:work." + (active ? "scheduled" : "done"),
            "buildcraft.work." + (active ? "scheduled" : "done")
        );
        this.active = active;
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
            "gate.trigger.machine." + (active ? "scheduled" : "done")
        );
    }

    @Override
    public SpriteHolder getSprite() {
        return active
            ? BCCoreSprites.TRIGGER_MACHINE_ACTIVE
            : BCCoreSprites.TRIGGER_MACHINE_INACTIVE;
    }

    @Override
    public boolean isTriggerActive(
        BlockEntity tile,
        Direction side,
        IStatementContainer container,
        IStatementParameter[] parameters
    ) {
        if (tile == null) {
            return false;
        }

        Direction capabilitySide = side == null ? null : side.getOpposite();

        IHasWork hasWork = tile.getCapability(
            TilesAPI.CAP_HAS_WORK,
            capabilitySide
        ).resolve().orElse(null);

        return hasWork != null && hasWork.hasWork() == active;
    }

    @Override
    public IStatement[] getPossible() {
        return new IStatement[] {
            BCCoreStatements.TRIGGER_MACHINE_ACTIVE,
            BCCoreStatements.TRIGGER_MACHINE_INACTIVE
        };
    }
}
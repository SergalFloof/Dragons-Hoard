package dragonshoard.misc.pipes.statements;

import java.util.Locale;

import net.minecraft.core.Direction;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.api.statements.IActionInternal;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;

import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.statements.BCStatement;
import dragonshoard.core.util.LocaleUtil;

import dragonshoard.misc.pipes.client.PipeSprites;

public class ActionPipeDirection extends BCStatement
        implements IActionInternal {

    public final Direction direction;

    public ActionPipeDirection(Direction direction) {
        super(
                "buildcraft:pipe.dir." + direction.getName().toLowerCase(Locale.ROOT),
                "buildcraft.pipe.dir." + direction.getName().toLowerCase(Locale.ROOT)
        );

        this.direction = direction;
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
                "gate.action.pipe.direction",
                LocaleUtil.localizeFacing(direction)
        );
    }

    @Override
    public IStatement rotateLeft() {
        Direction face = direction.getAxis() == Direction.Axis.Y
                ? direction
                : direction.getClockWise();

        return BCTransportStatements.ACTION_PIPE_DIRECTION[face.ordinal()];
    }

    @Override
    public void actionActivate(
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        // Pipes handle this action.
    }

    @Override
    public String toString() {
        return "ActionPipeDirection[" + direction + "]";
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public SpriteHolder getSprite() {
        return PipeSprites.getPipeDirection(direction);
    }

    @Override
    public IStatement[] getPossible() {
        return BCTransportStatements.ACTION_PIPE_DIRECTION;
    }
}
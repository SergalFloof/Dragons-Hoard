package dragonshoard.misc.pipes.statements;

import net.minecraft.world.item.DyeColor;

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

public class ActionPipeColor extends BCStatement
        implements IActionInternal {

    public final DyeColor color;

    public ActionPipeColor(DyeColor color) {
        super(
                "buildcraft:pipe.color." + color.getName(),
                "buildcraft.pipe." + color.getName()
        );

        this.color = color;
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
                "gate.action.pipe.item.color",
                LocaleUtil.localizeColour(color)
        );
    }

    @Override
    public void actionActivate(
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        // Pipes listen for this. No direct action is needed here.
    }

    @Override
    public IStatement[] getPossible() {
        return BCTransportStatements.ACTION_PIPE_COLOUR;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public SpriteHolder getSprite() {
        return PipeSprites.ACTION_PIPE_COLOUR[color.getId()];
    }
}
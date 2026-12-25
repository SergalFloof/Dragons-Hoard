package dragonshoard.misc.pipes.statements;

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
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourEmzuli.SlotIndex;
import dragonshoard.misc.pipes.statements.BCTransportStatements;

public class ActionExtractionPreset extends BCStatement
        implements IActionInternal {

    public final SlotIndex index;

    public ActionExtractionPreset(SlotIndex index) {
        super(
                "buildcraft:extraction.preset." + index.colour.getName(),
                "buildcraft.extraction.preset." + index.colour.getName()
        );

        this.index = index;
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
                "gate.action.extraction",
                LocaleUtil.localizeColour(index.colour)
        );
    }

    @Override
    public void actionActivate(
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        // The pipe handles this.
    }

    @Override
    public IStatement[] getPossible() {
        return BCTransportStatements.ACTION_EXTRACTION_PRESET;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public SpriteHolder getSprite() {
        return PipeSprites.ACTION_EXTRACTION_PRESET.get(index);
    }
}
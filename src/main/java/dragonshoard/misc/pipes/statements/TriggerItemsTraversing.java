package dragonshoard.misc.pipes.statements;

import net.minecraft.world.item.ItemStack;

import dragonshoard.api.gates.IGate;
import dragonshoard.api.pipes.core.PipeFlow;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.ITriggerInternal;
import dragonshoard.api.statements.StatementParameterItemStack;

import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.statements.BCStatement;
import dragonshoard.core.util.LocaleUtil;

import dragonshoard.misc.pipes.client.PipeSprites;
import dragonshoard.misc.pipes.core.flow.PipeFlowItems;

public class TriggerItemsTraversing extends BCStatement
        implements ITriggerInternal {

    public TriggerItemsTraversing() {
        super("buildcraft:pipe_contains_items");
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
                "gate.trigger.pipe.containsItems"
        );
    }

    @Override
    public SpriteHolder getSprite() {
        return PipeSprites.TRIGGER_ITEMS_TRAVERSING;
    }

    @Override
    public int maxParameters() {
        return 1;
    }

    @Override
    public IStatementParameter createParameter(int index) {
        return index == 0 ? StatementParameterItemStack.EMPTY : null;
    }

    @Override
    public boolean isTriggerActive(
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        if (!(source instanceof IGate gate)) {
            return false;
        }

        if (gate.getPipeHolder() == null
                || gate.getPipeHolder().getPipe() == null) {
            return false;
        }

        PipeFlow flow = gate.getPipeHolder()
                .getPipe()
                .getFlow();

        if (!(flow instanceof PipeFlowItems itemFlow)) {
            return false;
        }

        ItemStack filter = getParam(
                0,
                parameters,
                StatementParameterItemStack.EMPTY
        ).getItemStack();

        return itemFlow.containsItemMatching(filter);
    }
}
package dragonshoard.core.statements;

import dragonshoard.api.statements.IActionExternal;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.tiles.IControllable;
import dragonshoard.api.tiles.IControllable.Mode;
import dragonshoard.api.tiles.TilesAPI;
import dragonshoard.core.client.BCCoreSprites;
import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.util.LocaleUtil;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ActionMachineControl extends BCStatement
        implements IActionExternal {

    public final Mode mode;

    public ActionMachineControl(Mode mode) {
        super(
                "buildcraft:machine." + mode.lowerCaseName,
                "buildcraft.machine." + mode.lowerCaseName
        );

        this.mode = mode;
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
                "gate.action.machine." + mode.lowerCaseName
        );
    }

    @Override
    public void actionActivate(
            BlockEntity target,
            Direction side,
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        if (target == null || side == null) {
            return;
        }

        IControllable controllable = target.getCapability(
                TilesAPI.CAP_CONTROLLABLE,
                side.getOpposite()
        ).resolve().orElse(null);

        if (controllable != null
                && controllable.acceptsControlMode(mode)) {
            controllable.setControlMode(mode);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public SpriteHolder getSprite() {
        return BCCoreSprites.ACTION_MACHINE_CONTROL.get(mode);
    }

    @Override
    public IStatement[] getPossible() {
        return BCCoreStatements.ACTION_MACHINE_CONTROL;
    }
}
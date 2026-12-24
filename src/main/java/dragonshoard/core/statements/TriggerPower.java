package dragonshoard.core.statements;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;

import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.ITriggerExternal;
import dragonshoard.api.statements.ITriggerInternal;
import dragonshoard.core.client.BCCoreSprites;
import dragonshoard.core.client.sprite.SpriteHolderRegistry.SpriteHolder;
import dragonshoard.core.util.LocaleUtil;


public class TriggerPower extends BCStatement
        implements ITriggerInternal, ITriggerExternal {

    private final boolean high;

    public TriggerPower(boolean high) {
        super("buildcraft:energyStored" + (high ? "high" : "low"));
        this.high = high;
    }

    @Override
    public SpriteHolder getSprite() {
        return high
                ? BCCoreSprites.TRIGGER_POWER_HIGH
                : BCCoreSprites.TRIGGER_POWER_LOW;
    }

    @Override
    public String getDescription() {
        return LocaleUtil.localize(
                "gate.trigger.machine.energyStored."
                        + (high ? "high" : "low")
        );
    }

    public boolean isTriggeredEnergy(IEnergyStorage energy) {
        if (energy == null) {
            return false;
        }

        int capacity = energy.getMaxEnergyStored();

        if (capacity <= 0) {
            return false;
        }

        double level = energy.getEnergyStored() / (double) capacity;

        return high ? level > 0.95 : level < 0.05;
    }

    public static boolean isTriggeringTile(BlockEntity tile) {
        return isTriggeringTile(tile, null);
    }

    public static boolean isTriggeringTile(
            BlockEntity tile,
            Direction side
    ) {
        return tile != null
                && tile.getCapability(
                        ForgeCapabilities.ENERGY,
                        side
                ).isPresent();
    }

    protected boolean isActive(BlockEntity tile, Direction side) {
        if (tile == null) {
            return false;
        }

        IEnergyStorage energy = tile.getCapability(
                ForgeCapabilities.ENERGY,
                side
        ).resolve().orElse(null);

        return isTriggeredEnergy(energy);
    }

    @Override
    public boolean isTriggerActive(
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        return isActive(source.getTile(), null);
    }

    @Override
    public boolean isTriggerActive(
            BlockEntity target,
            Direction side,
            IStatementContainer source,
            IStatementParameter[] parameters
    ) {
        return isActive(
                target,
                side == null ? null : side.getOpposite()
        );
    }

    @Override
    public IStatement[] getPossible() {
        return BCCoreStatements.TRIGGER_POWER;
    }
}
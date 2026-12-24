package dragonshoard.core.statements;

import javax.annotation.Nonnull;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.StatementMouseClick;

import dragonshoard.core.client.BCCoreSprites;
import dragonshoard.core.util.LocaleUtil;

public enum StatementParamGateSideOnly implements IStatementParameter {

    ANY(false),
    SPECIFIC(true);

    public final boolean isSpecific;

    private static final StatementParamGateSideOnly[] POSSIBLE_ANY = {
            ANY, SPECIFIC
    };

    private static final StatementParamGateSideOnly[] POSSIBLE_SPECIFIC = {
            SPECIFIC, ANY
    };

    StatementParamGateSideOnly(boolean isSpecific) {
        this.isSpecific = isSpecific;
    }

    public static StatementParamGateSideOnly readFromNbt(CompoundTag nbt) {
        return nbt.getBoolean("isOn") ? SPECIFIC : ANY;
    }

    @Override
    public void writeToNbt(CompoundTag compound) {
        compound.putBoolean("isOn", isSpecific);
    }

    @Nonnull
    @Override
    public ItemStack getItemStack() {
        return ItemStack.EMPTY;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ISprite getSprite() {
        return isSpecific ? BCCoreSprites.PARAM_GATE_SIDE_ONLY : null;
    }

    @Override
    public DrawType getDrawType() {
        return DrawType.SPRITE_ONLY;
    }

    @Override
    public StatementParamGateSideOnly onClick(
            IStatementContainer source,
            IStatement stmt,
            ItemStack stack,
            StatementMouseClick mouse
    ) {
        return null;
    }

    @Override
    public String getDescription() {
        return isSpecific
                ? LocaleUtil.localize("gate.parameter.redstone.gateSideOnly")
                : "";
    }

    @Override
    public String getUniqueTag() {
        return "buildcraft:redstoneGateSideOnly";
    }

    @Override
    public IStatementParameter rotateLeft() {
        return this;
    }

    @Override
    public IStatementParameter[] getPossible(IStatementContainer source) {
        return isSpecific ? POSSIBLE_SPECIFIC : POSSIBLE_ANY;
    }
}
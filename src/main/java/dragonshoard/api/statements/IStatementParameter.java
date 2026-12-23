package dragonshoard.api.statements;

import javax.annotation.Nonnull;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public interface IStatementParameter extends IGuiSlot {

    @Nonnull
    ItemStack getItemStack();

    default DrawType getDrawType() {
        return DrawType.SPRITE_STACK;
    }

    IStatementParameter onClick(
            IStatementContainer container,
            IStatement statement,
            ItemStack itemStack,
            StatementMouseClick mouseClick
    );

    void writeToNbt(CompoundTag tag);

    default void writeToBuf(FriendlyByteBuf buffer) {
        CompoundTag tag = new CompoundTag();
        writeToNbt(tag);
        buffer.writeNbt(tag);
    }

    IStatementParameter rotateLeft();

    IStatementParameter[] getPossible(IStatementContainer container);

    default boolean isPossibleOrdered() {
        return false;
    }

    enum DrawType {
        SPRITE_ONLY,
        STACK_ONLY,
        STACK_ONLY_OR_QUESTION_MARK,
        SPRITE_STACK,
        SPRITE_STACK_OR_QUESTION_MARK,
        STACK_SPRITE,
        STACK_OR_QUESTION_MARK_THEN_SPRITE
    }
}
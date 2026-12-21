package dragonshoard.computers.shared.media.items;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.registry.ItemRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class ItemPrintout extends Item
{
    public static final int LINES_PER_PAGE = 21;
    public static final int LINE_MAX_LENGTH = 25;
    public static final int MAX_PAGES = 16;

    private static final String TAG_TYPE = "type";

    public enum Type
    {
        Single,
        Multiple,
        Book
    }

    public ItemPrintout()
    {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    @Nonnull
    public Component getName(@Nonnull ItemStack stack)
    {
        switch (getType(stack))
        {
            case Multiple:
                return Component.translatable("item.dragons_computers.pages");

            case Book:
                return Component.translatable("item.dragons_computers.book");

            case Single:
            default:
                return Component.translatable("item.dragons_computers.printout");
        }
    }

    @Override
    public void appendHoverText(
        @Nonnull ItemStack stack,
        @Nullable Level level,
        @Nonnull List<Component> tooltip,
        @Nonnull TooltipFlag flag)
    {
        String title = getTitle(stack);

        if (title != null && !title.isEmpty())
        {
            tooltip.add(Component.literal(title).withStyle(ChatFormatting.GRAY));
        }

        // Temporary printer diagnostic: show whether the finished item
        // actually contains the text which the GUI is supposed to display.
        CompoundTag nbt = stack.getTag();
        int storedLines = 0;
        String firstStoredLine = null;

        if (nbt != null)
        {
            for (int i = 0; i < getPageCount(stack) * LINES_PER_PAGE; i++)
            {
                String line = nbt.getString("line" + i);

                if (!line.isEmpty())
                {
                    storedLines++;

                    if (firstStoredLine == null)
                    {
                        firstStoredLine = line;
                    }
                }
            }
        }

        tooltip.add(
            Component.literal(
                "Stored text: " + storedLines + " / "
                    + (getPageCount(stack) * LINES_PER_PAGE) + " lines"
            ).withStyle(ChatFormatting.DARK_GRAY)
        );

        if (firstStoredLine != null)
        {
            tooltip.add(
                Component.literal("First line: " + firstStoredLine)
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
        }

        tooltip.add(
            Component.literal(
                "Colour data: "
                    + (nbt != null && nbt.contains("colour0") ? "present" : "missing")
            ).withStyle(ChatFormatting.DARK_GRAY)
        );
    }

    @Override
    @Nonnull
    public InteractionResultHolder<ItemStack> use(
        @Nonnull Level level,
        @Nonnull Player player,
        @Nonnull InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide)
        {
            DragonsComputers.proxy.getPrintoutGUI(player, hand);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Nonnull
    private static ItemStack createFromTitleAndText(
        Type type,
        String title,
        String[] text,
        String[] colours)
    {
        ItemStack stack = new ItemStack(ItemRegistration.PRINTOUT.get());
        CompoundTag nbt = stack.getOrCreateTag();

        nbt.putInt(TAG_TYPE, type.ordinal());

        if (title != null)
        {
            nbt.putString("title", title);
        }

        if (text != null)
        {
            nbt.putInt("pages", text.length / LINES_PER_PAGE);

            for (int i = 0; i < text.length; ++i)
            {
                if (text[i] != null)
                {
                    nbt.putString("line" + i, text[i]);
                }
            }
        }

        if (colours != null)
        {
            for (int i = 0; i < colours.length; ++i)
            {
                if (colours[i] != null)
                {
                    nbt.putString("colour" + i, colours[i]);
                }
            }
        }

        return stack;
    }

    @Nonnull
    public static ItemStack createSingleFromTitleAndText(
        String title,
        String[] text,
        String[] colours)
    {
        return createFromTitleAndText(Type.Single, title, text, colours);
    }

    @Nonnull
    public static ItemStack createMultipleFromTitleAndText(
        String title,
        String[] text,
        String[] colours)
    {
        return createFromTitleAndText(Type.Multiple, title, text, colours);
    }

    @Nonnull
    public static ItemStack createBookFromTitleAndText(
        String title,
        String[] text,
        String[] colours)
    {
        return createFromTitleAndText(Type.Book, title, text, colours);
    }

    public static Type getType(@Nonnull ItemStack stack)
    {
        CompoundTag nbt = stack.getTag();

        if (nbt != null && nbt.contains(TAG_TYPE))
        {
            int type = nbt.getInt(TAG_TYPE);

            if (type >= 0 && type < Type.values().length)
            {
                return Type.values()[type];
            }
        }

        // Fallback for stacks using the old metadata values.
        int damage = stack.getDamageValue();

        switch (damage)
        {
            case 1:
                return Type.Multiple;

            case 2:
                return Type.Book;

            case 0:
            default:
                return Type.Single;
        }
    }

    @Nullable
    public static String getTitle(@Nonnull ItemStack stack)
    {
        CompoundTag nbt = stack.getTag();

        if (nbt != null && nbt.contains("title"))
        {
            return nbt.getString("title");
        }

        return null;
    }

    public static int getPageCount(@Nonnull ItemStack stack)
    {
        CompoundTag nbt = stack.getTag();

        if (nbt != null && nbt.contains("pages"))
        {
            return nbt.getInt("pages");
        }

        return 1;
    }

    @Nonnull
    public static String[] getText(@Nonnull ItemStack stack)
    {
        CompoundTag nbt = stack.getTag();
        int numLines = getPageCount(stack) * LINES_PER_PAGE;

        String[] lines = new String[numLines];

        for (int i = 0; i < lines.length; ++i)
        {
            lines[i] = nbt != null ? nbt.getString("line" + i) : "";
        }

        return lines;
    }

    @Nonnull
    public static String[] getColours(@Nonnull ItemStack stack)
    {
        CompoundTag nbt = stack.getTag();
        int numLines = getPageCount(stack) * LINES_PER_PAGE;

        String[] lines = new String[numLines];

        for (int i = 0; i < lines.length; ++i)
        {
            lines[i] = nbt != null ? nbt.getString("colour" + i) : "";
        }

        return lines;
    }
}
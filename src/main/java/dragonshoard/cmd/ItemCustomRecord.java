
package dragonshoard.cmd;

import java.util.List;
import java.util.function.Supplier;

import dragonshoard.config.CMDConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ItemCustomRecord extends RecordItem {

    private final String displayName;

    public ItemCustomRecord(
            String name,
            Supplier<SoundEvent> soundEvent,
            int lengthInTicks) {

        super(
                1,
                soundEvent,
                new Properties().stacksTo(1),
                lengthInTicks
        );

        this.displayName = name;
    }

    public String getSongDisplayName() {
        return displayName;
    }

    public static String encodeName(String name) {
        StringBuilder encodedName = new StringBuilder();

        for (int i = 0; i < name.length(); i++) {
            if (i > 0) {
                encodedName.append('_');
            }

            encodedName.append((int) name.charAt(i));
        }

        return encodedName.toString();
    }

    public static String hashNameToIcon(String name) {
        int hash = 0;

        for (int i = 0; i < name.length(); i++) {
            hash += name.charAt(i);
        }

        return switch (hash % 11) {
            case 0 -> "minecraft:item/music_disc_13";
            case 1 -> "minecraft:item/music_disc_cat";
            case 2 -> "minecraft:item/music_disc_blocks";
            case 3 -> "minecraft:item/music_disc_chirp";
            case 4 -> "minecraft:item/music_disc_far";
            case 5 -> "minecraft:item/music_disc_mall";
            case 6 -> "minecraft:item/music_disc_mellohi";
            case 7 -> "minecraft:item/music_disc_stal";
            case 8 -> "minecraft:item/music_disc_strad";
            case 9 -> "minecraft:item/music_disc_ward";
            default -> "minecraft:item/music_disc_wait";
        };
    }

    @Override
    public Component getName(ItemStack stack) {
        if (CMDConfig.DISC_NAME_IS_SONG_NAME.get()) {
            return Component.literal(displayName);
        }

        return Component.translatable("item.minecraft.music_disc_13");
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag) {

        // Do not add RecordItem's default untranslated description.
        if (!CMDConfig.DISC_NAME_IS_SONG_NAME.get()) {
            tooltip.add(Component.literal(displayName));
        }
    }
    
    
}
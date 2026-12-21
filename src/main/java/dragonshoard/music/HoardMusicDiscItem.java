package dragonshoard.music;

import dragonshoard.config.MusicDiscConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

public class HoardMusicDiscItem extends RecordItem {

    private final String songTitle;

    public HoardMusicDiscItem(
            String songTitle,
            int comparatorOutput,
            Supplier<SoundEvent> soundSupplier,
            int lengthInTicks) {

        super(comparatorOutput, soundSupplier, new Properties().stacksTo(1), lengthInTicks);
        this.songTitle = songTitle;
    }

    public String getSongTitle() {
        return songTitle;
    }

    @Override
    public Component getName(ItemStack stack) {
        if (MusicDiscConfig.SHOW_SONG_AS_ITEM_NAME.get()) {
            return Component.literal(songTitle);
        }
        return Component.translatable("item.minecraft.music_disc_13");
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag) {

        if (!MusicDiscConfig.SHOW_SONG_AS_ITEM_NAME.get()) {
            tooltip.add(Component.literal(songTitle));
        }
    }
}

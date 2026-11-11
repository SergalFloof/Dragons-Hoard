
package dragonshoard.forestry.core.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class SoundUtil {
    @OnlyIn(Dist.CLIENT)
    public static void playButtonClick() {
        playSoundEvent(SoundEvents.UI_BUTTON_CLICK);
    }

    @OnlyIn(Dist.CLIENT)
    public static void playSoundEvent(Holder<SoundEvent> sound) {
        playSoundEvent(sound, 1.0F);
    }

    @OnlyIn(Dist.CLIENT)
    public static void playSoundEvent(Holder<SoundEvent> sound, float pitch) {
        Minecraft.getInstance()
            .getSoundManager()
            .play(SimpleSoundInstance.forUI(sound.value(), pitch));
    }
}

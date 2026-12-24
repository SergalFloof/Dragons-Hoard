package dragonshoard.core.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidStack;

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

    public static void playBucketEmpty(Level level, BlockPos pos, FluidStack fluid) {
        SoundEvent sound = fluid.getFluid().getFluidType()
            .getSound(SoundActions.BUCKET_EMPTY);

        if (sound == null) {
            sound = SoundEvents.BUCKET_EMPTY;
        }

        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    public static void playBucketFill(Level level, BlockPos pos, FluidStack fluid) {
        SoundEvent sound = fluid.getFluid().getFluidType()
            .getSound(SoundActions.BUCKET_FILL);

        if (sound == null) {
            sound = SoundEvents.BUCKET_FILL;
        }

        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
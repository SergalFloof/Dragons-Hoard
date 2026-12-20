package dragonshoard.arboretum.core.machines.component;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;

public interface IRender {

    interface DisplayTick {
        @OnlyIn(Dist.CLIENT)
        void onDisplayTick(Level level, BlockPos pos, RandomSource random);
    }

    interface RandomDisplayTick {
        @OnlyIn(Dist.CLIENT)
        void onRandomDisplayTick(Level level, BlockPos pos, RandomSource random);
    }

    interface Render {
        @OnlyIn(Dist.CLIENT)
        void renderInWorld(
                PoseStack poseStack,
                MultiBufferSource buffer,
                float partialTick,
                int packedLight,
                int packedOverlay
        );
    }
}
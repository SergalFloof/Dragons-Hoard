package dragonshoard.api.pipes.core;

import com.mojang.blaze3d.vertex.BufferBuilder;

public interface IPipeFlowRenderer<F extends PipeFlow> {

    void render(
            F flow,
            double x,
            double y,
            double z,
            float partialTicks,
            BufferBuilder bufferBuilder
    );
}
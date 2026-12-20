package dragonshoard.arboretum.book.gui.elements;

import javax.annotation.Nullable;
import java.util.stream.IntStream;

import com.mojang.math.Axis;

import dragonshoard.arboretum.api.gui.events.GuiEvent;
import dragonshoard.arboretum.book.data.structure.BlockData;
import dragonshoard.arboretum.book.data.structure.StructureBlockAccess;
import dragonshoard.arboretum.book.data.structure.StructureInfo;
import dragonshoard.arboretum.book.gui.GuiForesterBook;
import dragonshoard.arboretum.core.gui.elements.GuiElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MultiblockElement extends GuiElement {
    private float scale = 50.0F;
    private float xTranslate = 0F;
    private float yTranslate = 0F;

    private boolean canTick = false;
    private int tick = 0;

    private float rotX;
    private float rotY;

    private StructureInfo structureData;
    private StructureBlockAccess blockAccess;

    @Nullable
    private int[] lastClick = null;

    private int fullStructureSteps = 5;

    public MultiblockElement(
            int x,
            int y,
            int width,
            int height,
            int[] size,
            BlockData[] structure) {

        super(x, y, width, height);

        if (size.length == 3) {
            scale = 100f / (float) IntStream.of(size).max().getAsInt();

            float sx = (float) width / (float) GuiForesterBook.PAGE_WIDTH;
            float sy = (float) height / (float) GuiForesterBook.PAGE_HEIGHT;

            scale *= Math.min(sx, sy);

            xTranslate = x + (float) width / 2.0F;
            yTranslate = y + (float) height / 2.0F;
        }

        structureData = new StructureInfo(
                size[0],
                size[1],
                size[2],
                structure
        );

        blockAccess = new StructureBlockAccess(structureData);

        rotX = 25;
        rotY = -45;

        addSelfEventHandler(
                GuiEvent.DownEvent.class,
                event -> lastClick = new int[]{event.getX(), event.getY()}
        );

        addSelfEventHandler(
                GuiEvent.UpEvent.class,
                event -> lastClick = null
        );
    }

    @Override
    public boolean canMouseOver() {
        return true;
    }

    @Override
    public void drawElement(GuiGraphics graphics, int mouseX, int mouseY) {
        Minecraft minecraft = Minecraft.getInstance();

        // Handle dragging to rotate the structure.
        if (lastClick != null) {
            boolean leftDown = minecraft.mouseHandler.isLeftPressed();
            boolean rightDown = minecraft.mouseHandler.isRightPressed();

            if (leftDown || rightDown) {
                int dx = mouseX - lastClick[0];
                int dy = mouseY - lastClick[1];

                float maxSpeed = 10f;
                float changeY = Math.min(maxSpeed, dx / 10f);
                float changeX = Math.min(maxSpeed, dy / 10f);

                rotY += changeY;
                rotX += changeX;
            } else {
                lastClick = null;
            }
        }

        // Advance the structure animation.
        if (canTick) {
            if (++tick % 20 == 0
                    && (structureData.canStep() || ++fullStructureSteps >= 5)) {

                structureData.step();
                fullStructureSteps = 0;
            }
        } else {
            structureData.reset();
            structureData.setShowLayer(9);
        }

        int structureLength = structureData.structureLength;
        int structureWidth = structureData.structureWidth;
        int structureHeight = structureData.structureHeight;

        // Prepare the GUI pose stack.
        graphics.pose().pushPose();

        graphics.pose().translate(
                xTranslate,
                yTranslate,
                Math.max(
                        structureHeight,
                        Math.max(structureWidth, structureLength)
                )
        );

        graphics.pose().scale(scale, -scale, 1.0F);

        graphics.pose().mulPose(Axis.XP.rotationDegrees(rotX));
        graphics.pose().mulPose(Axis.YP.rotationDegrees(rotY));

        graphics.pose().translate(
                (float) structureLength / -2f,
                (float) structureHeight / -2f,
                (float) structureWidth / -2f
        );

        BlockRenderDispatcher blockRender =
                minecraft.getBlockRenderer();

        MultiBufferSource.BufferSource bufferSource =
                minecraft.renderBuffers().bufferSource();

        // Render the structure block by block.
        for (int h = 0; h < structureHeight; h++) {
            for (int l = 0; l < structureLength; l++) {
                for (int w = 0; w < structureWidth; w++) {
                    BlockPos pos = new BlockPos(l, h, w);

                    if (!blockAccess.isAirBlock(pos)) {
                        BlockState state = blockAccess.getBlockState(pos);

                        graphics.pose().pushPose();

                        graphics.pose().translate(l, h, w);

                        blockRender.renderSingleBlock(
                                state,
                                graphics.pose(),
                                bufferSource,
                                LightTexture.FULL_BRIGHT,
                                OverlayTexture.NO_OVERLAY
                        );

                        graphics.pose().popPose();
                    }
                }
            }
        }

        bufferSource.endBatch();

        graphics.pose().popPose();
    }
}
package dragonshoard.computers.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;

import dragonshoard.computers.ComputerCraft;
import dragonshoard.computers.ComputerCraftUtil;
import dragonshoard.computers.client.gui.FixedWidthFontRenderer;
import dragonshoard.computers.core.terminal.Terminal;
import dragonshoard.computers.core.terminal.TextBuffer;
import dragonshoard.computers.shared.common.ClientTerminal;
import dragonshoard.computers.shared.peripheral.monitor.TileMonitor;
import dragonshoard.computers.shared.util.DirectionUtil;
import dragonshoard.computers.shared.util.Palette;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;

public class TileEntityMonitorRenderer
    implements BlockEntityRenderer<TileMonitor>
{
    public TileEntityMonitorRenderer(
        BlockEntityRendererProvider.Context context
    )
    {
    }

    @Override
    public void render(
        TileMonitor monitor,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    )
    {
        if (monitor == null)
        {
            return;
        }

        TileMonitor origin = monitor.getOrigin();

        if (origin == null)
        {
            return;
        }

        boolean terminalChanged = origin.pollChanged();

        BlockPos monitorPos = monitor.getBlockPos();
        BlockPos originPos = origin.getBlockPos();

        poseStack.pushPose();
        RenderSystem.depthMask(false);

        try
        {
            // Move to the origin monitor.
            poseStack.translate(
                originPos.getX() - monitorPos.getX(),
                originPos.getY() - monitorPos.getY(),
                originPos.getZ() - monitorPos.getZ()
            );

            // Determine monitor orientation.
            float yaw = DirectionUtil
                .toYawAngle(origin.getDirection());

            float pitch = DirectionUtil
                .toPitchAngle(origin.getFront());

            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(pitch));

            poseStack.translate(
                -0.5 + TileMonitor.RENDER_BORDER + TileMonitor.RENDER_MARGIN,
                origin.getHeight() - 0.5 -
                    (TileMonitor.RENDER_BORDER + TileMonitor.RENDER_MARGIN),
                0.5
            );

            double xSize = origin.getWidth() -
                2.0 * (TileMonitor.RENDER_MARGIN + TileMonitor.RENDER_BORDER);

            double ySize = origin.getHeight() -
                2.0 * (TileMonitor.RENDER_MARGIN + TileMonitor.RENDER_BORDER);

            // Get terminal.
            ClientTerminal clientTerminal = origin.getClientTerminal();

            Terminal terminal = clientTerminal.getTerminal();

            if (terminalChanged)
            {
                ComputerCraft.log.info(
                    "Monitor renderer UPDATE: renderedBlock={}, origin={}, terminal={}, firstLine={}",
                    monitorPos,
                    originPos,
                    terminal != null,
                    terminal == null ? "<null>" : terminal.getLine(0).toString()
                );
            }

            FixedWidthFontRenderer fontRenderer =
                (FixedWidthFontRenderer)
                    ComputerCraft.proxy.getFixedWidthFontRenderer();

            // The monitor block's front face has already written to the depth
            // buffer. Do not depth-test the terminal against that coplanar face,
            // or the screen background can be hidden by the block texture.
            // Reset the global shader tint: a colour left by another renderer
            // would tint every terminal background and text vertex.
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableDepthTest();

            try
            {
                if (terminal != null)
                {
                    renderTerminal(
                        origin,
                        terminal,
                        clientTerminal,
                        fontRenderer,
                        poseStack,
                        xSize,
                        ySize
                    );
                }
                else
                {
                    renderBlankScreen(fontRenderer, poseStack, xSize, ySize);
                }
            }
            finally
            {
                RenderSystem.enableDepthTest();
            }

            // Match the legacy renderer: write screen depth without changing colour.
            // This prevents later geometry from drawing over the terminal surface.
            renderDepthBlocker(poseStack, xSize, ySize);

        }
        finally
        {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
            poseStack.popPose();
        }
    }

    private void renderTerminal(
        TileMonitor origin,
        Terminal terminal,
        ClientTerminal clientTerminal,
        FixedWidthFontRenderer fontRenderer,
        PoseStack poseStack,
        double xSize,
        double ySize
    )
    {
        // Keep the monitor's black background truly black without changing
        // the shared terminal palette used by computer and pocket GUIs.
        Palette palette = new Palette();
        Palette terminalPalette = terminal.getPalette();

        for (int i = 0; i < 16; i++)
        {
            double[] colour = terminalPalette.getColour(i);
            palette.setColour(i, colour[0], colour[1], colour[2]);
        }

        palette.setColour(0, 0.0, 0.0, 0.0);

        boolean greyscale = !clientTerminal.isColour();

        int width = terminal.getWidth();
        int height = terminal.getHeight();

        double xScale = xSize /
            (width * FixedWidthFontRenderer.FONT_WIDTH);

        double yScale = ySize /
            (height * FixedWidthFontRenderer.FONT_HEIGHT);

        poseStack.pushPose();

        try
        {
        	poseStack.scale(
                (float) xScale,
                (float) -yScale,
                1.0F
            );

            double marginXSize =
                TileMonitor.RENDER_MARGIN / xScale;

            double marginYSize =
                TileMonitor.RENDER_MARGIN / yScale;

            double marginSquash =
                marginYSize / FixedWidthFontRenderer.FONT_HEIGHT;

            // Top and bottom margins.
            poseStack.pushPose();

            try
            {
            	poseStack.scale(
                    1.0F,
                    (float) marginSquash,
                    1.0F
                );

            	poseStack.translate(
                    0.0,
                    -marginYSize / marginSquash,
                    0.0
                );

                fontRenderer.drawStringBackgroundPart(
                		poseStack,
                    0,
                    0,
                    terminal.getBackgroundColourLine(0),
                    marginXSize,
                    marginXSize,
                    greyscale,
                    palette
                );

                poseStack.translate(
                    0.0,
                    (marginYSize +
                        height * FixedWidthFontRenderer.FONT_HEIGHT) /
                        marginSquash,
                    0.0
                );

                fontRenderer.drawStringBackgroundPart(
                		poseStack,
                    0,
                    0,
                    terminal.getBackgroundColourLine(height - 1),
                    marginXSize,
                    marginXSize,
                    greyscale,
                    palette
                );
            }
            finally
            {
            	poseStack.popPose();
            }

            // Draw terminal backgrounds.
            for (int y = 0; y < height; y++)
            {
                fontRenderer.drawStringBackgroundPart(
                		poseStack,
                    0,
                    FixedWidthFontRenderer.FONT_HEIGHT * y,
                    terminal.getBackgroundColourLine(y),
                    marginXSize,
                    marginXSize,
                    greyscale,
                    palette
                );
            }

            // Draw terminal text.
            for (int y = 0; y < height; y++)
            {
                fontRenderer.drawStringTextPart(
                		poseStack,
                    0,
                    FixedWidthFontRenderer.FONT_HEIGHT * y,
                    terminal.getLine(y),
                    terminal.getTextColourLine(y),
                    greyscale,
                    palette
                );
            }

            // Draw cursor.
            int cursorX = terminal.getCursorX();
            int cursorY = terminal.getCursorY();

            if (ComputerCraftUtil.getGlobalCursorBlink() &&
                terminal.getCursorBlink() &&
                cursorX >= 0 && cursorX < width &&
                cursorY >= 0 && cursorY < height)
            {
                TextBuffer cursor = new TextBuffer("_");

                TextBuffer cursorColour = new TextBuffer(
                    "0123456789abcdef".charAt(
                        terminal.getTextColour()
                    ),
                    1
                );

                fontRenderer.drawString(
                	poseStack,
                    cursor,
                    FixedWidthFontRenderer.FONT_WIDTH * cursorX,
                    FixedWidthFontRenderer.FONT_HEIGHT * cursorY,
                    cursorColour,
                    null,
                    0,
                    0,
                    greyscale,
                    palette
                );
            }
        }
        finally
        {
        	poseStack.popPose();
        }
    }

    private void renderDepthBlocker(
        PoseStack poseStack,
        double xSize,
        double ySize
    )
    {
        RenderSystem.depthMask(true);
        RenderSystem.colorMask(false, false, false, false);

        try
        {
            RenderSystem.setShader(GameRenderer::getPositionShader);

            BufferBuilder buffer = Tesselator.getInstance().getBuilder();
            buffer.begin(
                VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION
            );

            var matrix = poseStack.last().pose();
            float left = (float) -TileMonitor.RENDER_MARGIN;
            float right = (float) (xSize + TileMonitor.RENDER_MARGIN);
            float top = (float) TileMonitor.RENDER_MARGIN;
            float bottom = (float) (-ySize - TileMonitor.RENDER_MARGIN);

            buffer.vertex(matrix, left, bottom, 0.0F).endVertex();
            buffer.vertex(matrix, right, bottom, 0.0F).endVertex();
            buffer.vertex(matrix, right, top, 0.0F).endVertex();
            buffer.vertex(matrix, left, top, 0.0F).endVertex();

            BufferUploader.drawWithShader(buffer.end());
        }
        finally
        {
            RenderSystem.colorMask(true, true, true, true);
        }
    }

    private void renderBlankScreen(
    	    FixedWidthFontRenderer fontRenderer,
    	    PoseStack poseStack,
    	    double xSize,
    	    double ySize
    	)
    	{
    	    poseStack.pushPose();

    	    try
    	    {
    	        double xScale = xSize / 16.0;
    	        double yScale = ySize / 16.0;

    	        poseStack.scale(
    	            (float) xScale,
    	            (float) -yScale,
    	            1.0F
    	        );

    	        fontRenderer.drawRect(
    	            poseStack,
    	            0,
    	            0,
    	            16,
    	            16,
    	            0xFF000000
    	        );
    	    }
    	    finally
    	    {
    	        poseStack.popPose();
    	    }
    	}
}
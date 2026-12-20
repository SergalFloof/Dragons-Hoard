package dragonshoard.arboretum.factory.machines.lumbermill.window;

import dragonshoard.arboretum.api.core.gui.IPoint;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.MinecraftGUI;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlProgressBase;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.StandardTexture;
import dragonshoard.arboretum.core.gui.resource.textures.Texture;
import dragonshoard.arboretum.core.gui.window.Panel;
import dragonshoard.arboretum.core.texture.ForestryTexture;
import dragonshoard.arboretum.factory.machines.lumbermill.LumbermillMachine;
import dragonshoard.arboretum.factory.recipes.LumbermillRecipeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlLumbermillProgress extends ControlProgressBase {

    private static final Texture SAW =
            new StandardTexture(0, 0, 6, 32, ForestryTexture.GUI);

    private static final Texture SAW_2 =
            new StandardTexture(2, 0, 4, 32, ForestryTexture.GUI);

    private float oldProgress;
    private float animation;

    protected ControlLumbermillProgress(
            final IWidget parent,
            final int x,
            final int y
    ) {
        super(parent, x, y, 66, 18);

        this.oldProgress = 0.0F;
        this.animation = 0.0F;

        new Panel(this, 0, 0, 66, 18, MinecraftGUI.PanelType.BLACK);
    }

    @Override
    public void onUpdateClient() {
        super.onUpdateClient();

        if (this.oldProgress != this.progress) {
            this.oldProgress = this.progress;
            this.animation += 5.0F;
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderForeground(
            final int guiWidth,
            final int guiHeight
    ) {
        final int sawX = (int) (63 * this.progress);
        final int sawY = -8 + Math.round(
                6 * (float) Math.sin(this.animation)
        );

        final ItemStack item = Window.get(this)
                .getInventory()
                .getItem(LumbermillMachine.SLOT_LOG);

        if (!item.isEmpty() && item.getItem() instanceof BlockItem) {
            final TextureAtlasSprite inputSprite = getWoodSprite(item);

            for (int i = 0; i < 4; ++i) {
                RenderUtil.drawSprite(
                        new Point(1 + i * 16, 1),
                        inputSprite
                );
            }

            final Level level = Minecraft.getInstance().level;
            final ItemStack result =
                    LumbermillRecipeManager.getPlankProduct(item, level);

            if (!result.isEmpty()
                    && result.getItem() instanceof BlockItem) {
                final TextureAtlasSprite outputSprite = getWoodSprite(result);
                final IPoint absolutePosition = this.getAbsolutePosition();
                final GuiGraphics graphics = RenderUtil.getGuiGraphics();

                if (graphics != null) {
                    graphics.enableScissor(
                            (int) absolutePosition.xPos(),
                            (int) absolutePosition.yPos(),
                            (int) (absolutePosition.xPos()
                                    + Math.round(this.progress * 64) + 2),
                            (int) (absolutePosition.yPos() + 18)
                    );

                    for (int i = 0; i < 4; ++i) {
                        RenderUtil.drawSprite(
                                new Point(1 + i * 16, 1),
                                outputSprite
                        );
                    }

                    graphics.disableScissor();
                }
            }
        }

        // Draw the saw after the wood layers so it remains in the foreground.
        CraftGUI.RENDER.texture(SAW, new Point(sawX, sawY));
        CraftGUI.RENDER.texture(
                SAW_2,
                new Point(sawX + 2, sawY)
        );
    }

    @OnlyIn(Dist.CLIENT)
    private TextureAtlasSprite getWoodSprite(final ItemStack stack) {
        final Minecraft minecraft = Minecraft.getInstance();

        final BakedModel model = minecraft.getItemRenderer().getModel(
                stack,
                minecraft.level,
                null,
                0
        );

        final TextureAtlasSprite sprite = model.getParticleIcon();

        if (sprite == minecraft.getTextureAtlas(
                net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS
        ).apply(
                net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS
        )) {
            return getWoodSprite(new ItemStack(Blocks.OAK_LOG));
        }

        return sprite;
    }
}

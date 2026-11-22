package dragonshoard.binnie.core.integration.jei;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.minecraft.GuiCraftGUI;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;

import mezz.jei.api.registration.IGuiHandlerRegistration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.Rect2i;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.Optional;

@OnlyIn(Dist.CLIENT)
@JeiPlugin
public class CoreJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation("dragonshoard", "core_jei_plugin");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(
            GuiCraftGUI.class,
            new CoreGuiHandler()
        );
    }

    private static class CoreGuiHandler implements IGuiContainerHandler<GuiCraftGUI> {

        @Override
        public Optional<?> getClickableIngredientUnderMouse(
            IClickableIngredientFactory factory,
            GuiCraftGUI guiContainer,
            double mouseX,
            double mouseY
        ) {
            IWidget widget = guiContainer.getWidgetUnderMouse();

            if (widget == null || !widget.isVisible() || !widget.isEnabled()) {
                return Optional.empty();
            }

            Object ingredient = widget.getIngredient();

            if (ingredient == null) {
                return Optional.empty();
            }

            var position = widget.getAbsolutePosition();

            Rect2i area = new Rect2i(
                position.xPos(),
                position.yPos(),
                widget.getWidth(),
                widget.getHeight()
            );

            return factory.createBuilder(ingredient).buildWithArea(area);
        }
    }
}
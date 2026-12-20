
package dragonshoard.arboretum.core.integration.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IClickableIngredient;

import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;

import java.util.Optional;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.minecraft.GuiCraftGUI;

@OnlyIn(Dist.CLIENT)
@JeiPlugin
public class CoreJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(Constants.MOD_ID, "core_jei_plugin");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(
                GuiCraftGUI.class,
                new CoreGuiHandler()
        );
    }

    private static class CoreGuiHandler
            implements IGuiContainerHandler<GuiCraftGUI> {

        @Override
        public Optional<? extends IClickableIngredient<?>>
                getClickableIngredientUnderMouse(
                        IClickableIngredientFactory factory,
                        GuiCraftGUI guiContainer,
                        double mouseX,
                        double mouseY
                ) {

            IWidget widget = guiContainer.getWidgetUnderMouse();

            if (widget == null
                    || !widget.isVisible()
                    || !widget.isEnabled()) {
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

            if (ingredient instanceof ItemStack itemStack) {
                return factory.createBuilder(itemStack)
                        .buildWithArea(area);
            }

            if (ingredient instanceof FluidStack fluidStack) {
                return factory.createBuilder(
                        ForgeTypes.FLUID_STACK,
                        fluidStack
                ).buildWithArea(area);
            }

            return Optional.empty();
        }
    }
}

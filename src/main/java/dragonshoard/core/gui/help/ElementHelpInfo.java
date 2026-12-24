package dragonshoard.core.gui.help;

import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.util.LocaleUtil;
import dragonshoard.core.util.StringUtilBC;
import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.elem.GuiElementContainerHelp;
import dragonshoard.core.gui.elem.GuiElementText;

import java.util.List;

import net.minecraft.client.Minecraft;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ElementHelpInfo {

    public final String title;
    public final int colour;
    public final String[] localeKeys;
    public final boolean isPreTranslated;

    public ElementHelpInfo(String title, int colour, String... localeKeys) {
        this.title = title;
        this.colour = colour;
        this.localeKeys = localeKeys;
        this.isPreTranslated = false;
    }

    public ElementHelpInfo(
            String title,
            int colour,
            boolean isPreTranslated,
            String... localeKeys
    ) {
        this.title = title;
        this.colour = colour;
        this.localeKeys = localeKeys;
        this.isPreTranslated = isPreTranslated;
    }

    public static ElementHelpInfo preTranslated(
            String title,
            int colour,
            String... lines
    ) {
        return new ElementHelpInfo(title, colour, true, lines);
    }

    @OnlyIn(Dist.CLIENT)
    public final HelpPosition target(IGuiArea target) {
        return new HelpPosition(this, target);
    }

    @OnlyIn(Dist.CLIENT)
    public void addGuiElements(GuiElementContainerHelp container) {
        BuildCraftGui gui = container.gui;
        int y = 20;

        for (String key : this.localeKeys) {
            if (key == null) {
                y += Minecraft.getInstance().font.lineHeight + 5;
            } else {
                String localized = this.isPreTranslated
                        ? key
                        : LocaleUtil.localize(key);

                List<String> lines = StringUtilBC.splitIntoLines(localized);

                for (String line : lines) {
                    GuiElementText elemText = new GuiElementText(
                            gui,
                            (IGuiPosition) container.offset(0.0D, y),
                            line,
                            0
                    );

                    container.add((IGuiElement) elemText);
                    y += (int) (elemText.getHeight() + 5.0D);
                }
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static final class HelpPosition {

        public final ElementHelpInfo info;
        public final IGuiArea target;

        private HelpPosition(ElementHelpInfo info, IGuiArea target) {
            this.info = info;
            this.target = target;
        }
    }
}
package dragonshoard.arboretum.core.gui;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;

import org.lwjgl.glfw.GLFW;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public final class KeyBindings {

	private static final String CATEGORY_NAME = "Arboretum";

    public static final KeyMapping holdForHelpTooltips;

    private static final List<KeyMapping> allBindings;

    static {
        allBindings = ImmutableList.of(
                holdForHelpTooltips = new KeyMapping(
                		"key.arboretum.hold_for_help_tooltips",
                        KeyConflictContext.GUI,
                        InputConstants.Type.KEYSYM,
                        GLFW.GLFW_KEY_TAB,
                        CATEGORY_NAME
                )
        );
    }

    private KeyBindings() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        for (KeyMapping binding : allBindings) {
            event.register(binding);
        }
    }
}
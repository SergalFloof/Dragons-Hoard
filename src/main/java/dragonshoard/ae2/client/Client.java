package dragonshoard.ae2.client;

import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.StyleManager;
import dragonshoard.DragonsHoard;
import dragonshoard.ae2.gui.advancedInscriber.AdvancedInscriberRootPanel;
import dragonshoard.ae2.gui.crystalGrowth.CrystalGrowthRootPanel;
import dragonshoard.ae2.render.AdvancedInscriberTESR;
import dragonshoard.ae2.render.CrystalGrowthRenderer;
import dragonshoard.ae2.gui.advancedInscriber.AdvancedInscriberMenu;
import dragonshoard.ae2.gui.crystalGrowth.CrystalGrowthMenu;
import dragonshoard.registry.AE2;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;

@Mod.EventBusSubscriber(
        modid = DragonsHoard.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class Client {

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
        	
        	ItemBlockRenderTypes.setRenderLayer(
        	        AE2.CRYSTAL_GROWTH.get(),
        	        RenderType.translucent()
        	);

            BlockEntityRenderers.register(
                    AE2.ADVANCED_INSCRIBER_BE.get(),
                    AdvancedInscriberTESR::new
            );

            BlockEntityRenderers.register(
                    AE2.CRYSTAL_GROWTH_BE.get(),
                    CrystalGrowthRenderer::new
            );

            MenuScreens.register(
            		AE2.ADVANCED_INSCRIBER_MENU.get(),
                    (AdvancedInscriberMenu menu, Inventory playerInv, Component title) -> {
                        ScreenStyle style;

                        try {
                            style = StyleManager.loadStyleDoc(
                                    "/screens/advanced_inscriber.json"
                            );
                        } catch (Exception e) {
                            throw new RuntimeException(
                                    "Failed to read Advanced Inscriber screen JSON",
                                    e
                            );
                        }

                        return new AdvancedInscriberRootPanel(
                                menu,
                                playerInv,
                                title,
                                style
                        );
                    }
            );

            MenuScreens.register(
                    CrystalGrowthMenu.CRYSTAL_GROWTH_SHT,
                    (CrystalGrowthMenu menu, Inventory playerInv, Component title) -> {
                        ScreenStyle style;

                        try {
                            style = StyleManager.loadStyleDoc(
                                    "/screens/crystal_growth.json"
                            );
                        } catch (Exception e) {
                            throw new RuntimeException(
                                    "Failed to read Crystal Growth screen JSON",
                                    e
                            );
                        }

                        return new CrystalGrowthRootPanel(
                                menu,
                                playerInv,
                                title,
                                style
                        );
                    }
            );
        });
    }
}
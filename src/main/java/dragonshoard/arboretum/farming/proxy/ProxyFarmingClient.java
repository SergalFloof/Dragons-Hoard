package dragonshoard.arboretum.farming.proxy;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.models.ModelManager;
import dragonshoard.arboretum.farming.models.ModelFarmBlock;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.core.client.model.BlockModelEntry;

@SuppressWarnings("unused")
@OnlyIn(Dist.CLIENT)
public class ProxyFarmingClient extends ProxyFarming {

    @Override
    public void initializeModels() {
        ModelManager.getInstance().registerCustomBlockModel(
                new BlockModelEntry(
                        new ResourceLocation("arboretum", "ffarm"),
                        new ModelResourceLocation("arboretum", "ffarm", "inventory"),
                        new ModelFarmBlock(),
                        BlockRegistration.FARM.get()
                )
        );
    }

    @Mod.EventBusSubscriber(
            modid = Constants.MOD_ID,
            bus = Mod.EventBusSubscriber.Bus.MOD,
            value = Dist.CLIENT
    )
    public static final class ClientEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            // Farm overlay textures contain transparent pixels. Render them
            // with cutout so transparent areas reveal the material beneath
            // instead of being drawn as black in the solid render pass.
            event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(
                    BlockRegistration.FARM.get(),
                    RenderType.cutout()
            ));
        }
    }
}

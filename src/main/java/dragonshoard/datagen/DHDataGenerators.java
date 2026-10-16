package dragonshoard.datagen;

import dragonshoard.DragonsHoard;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = DragonsHoard.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD
)
public class DHDataGenerators {

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        event.getGenerator().addProvider(
                true,
                new DHBlockModelProvider(
                        event.getGenerator().getPackOutput(),
                        event.getExistingFileHelper()
                )
        );
    }
}
package dragonshoard.datagen;

import appeng.datagen.providers.models.AE2BlockStateProvider;
import dragonshoard.DragonsHoard;
import dragonshoard.registry.AE2;
import net.minecraft.data.PackOutput;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraftforge.common.data.ExistingFileHelper;

public class DHBlockModelProvider extends AE2BlockStateProvider {

    public DHBlockModelProvider(
            PackOutput packOutput,
            ExistingFileHelper existingFileHelper) {
        super(
                packOutput,
                DragonsHoard.MOD_ID,
                existingFileHelper
        );
    }

    @Override
    protected void registerStatesAndModels() {
        var inscriber = models().getExistingFile(
                DragonsHoard.id("block/advanced_inscriber")
        );

        var generator = MultiVariantGenerator.multiVariant(
                AE2.ADVANCED_INSCRIBER.get(),
                Variant.variant().with(
                        VariantProperties.MODEL,
                        inscriber.getLocation()
                )
        );

        generator.with(createFacingSpinDispatch());

        registeredBlocks.put(
                AE2.ADVANCED_INSCRIBER.get(),
                () -> generator.get().getAsJsonObject()
        );
    }
}
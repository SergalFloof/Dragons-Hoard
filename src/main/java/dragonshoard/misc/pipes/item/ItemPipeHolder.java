
package dragonshoard.misc.pipes.item;

import java.util.List;
import dragonshoard.api.pipes.core.IItemPipe;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class ItemPipeHolder extends BlockItem implements IItemPipe {

    public final PipeDefinition definition;

    protected ItemPipeHolder(
            Block block,
            PipeDefinition definition,
            Item.Properties properties
    ) {
        super(block, properties);
        this.definition = definition;
    }

    public static ItemPipeHolder create(
            Block block,
            PipeDefinition definition
    ) {
        return new ItemPipeHolder(
                block,
                definition,
                new Item.Properties()
        );
    }

    public ItemPipeHolder registerWithPipeApi() {
        PipeApi.pipeRegistry.setItemForPipe(definition, this);
        return this;
    }

    @Override
    public String getDescriptionId() {
        return "item." + BuiltInRegistries.ITEM.getKey(this);
    }

    @Override
    public PipeDefinition getDefinition() {
        return definition;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        tooltip.add(Component.translatable(
                "tooltip.dragons_hoard." + definition.identifier.getPath()
        ).withStyle(ChatFormatting.GRAY));

        if (definition.flowType == PipeApi.flowFluids) {
            PipeApi.FluidTransferInfo info =
                    PipeApi.getFluidTransferInfo(definition);

            tooltip.add(Component.literal(
                    info.transferPerTick + " mB/t"
            ).withStyle(ChatFormatting.GRAY));

        } else if (definition.flowType == PipeApi.flowRf
                && PipeApi.flowRf != null) {
            PipeApi.RedstoneFluxTransferInfo info =
                    PipeApi.getRfTransferInfo(definition);

            tooltip.add(Component.literal(
                    info.transferPerTick + " RF/t"
            ).withStyle(ChatFormatting.GRAY));
        }
    }
}

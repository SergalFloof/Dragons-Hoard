
package dragonshoard.arboretum.core.commands;

import com.mojang.brigadier.CommandDispatcher;

import dragonshoard.arboretum.api.apiculture.EnumBeeChromosome;
import dragonshoard.arboretum.api.arboriculture.EnumTreeChromosome;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.arboretum.apiculture.genetics.BeeGenome;
import dragonshoard.arboretum.arboriculture.genetics.TreeGenome;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.lepidopterology.genetics.ButterflyGenome;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class CommandListAlleles {

    private CommandListAlleles() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher =
                event.getDispatcher();

        dispatcher.register(
                Commands.literal(Constants.MOD_ID)
                        .then(Commands.literal("listAlleles")
                                .requires(source -> source.hasPermission(2))
                                .executes(context ->
                                        execute(context.getSource())
                                )
                        )
        );
    }

    private static int execute(CommandSourceStack source)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {

        Player player = source.getPlayerOrException();

        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);

        IIndividual individual =
                AlleleManager.alleleRegistry.getIndividual(stack);

        if (individual == null) {
            return 0;
        }

        IGenome genome = individual.getGenome();

        IChromosomeType[] types = null;

        if (genome instanceof BeeGenome) {
            types = EnumBeeChromosome.values();
        } else if (genome instanceof TreeGenome) {
            types = EnumTreeChromosome.values();
        } else if (genome instanceof ButterflyGenome) {
            types = EnumButterflyChromosome.values();
        }

        if (types == null) {
            return 0;
        }

        for (IChromosomeType type : types) {
            String message = type.getName()
                    + ": "
                    + genome.getActiveAllele(type).getAlleleName()
                    + " "
                    + genome.getInactiveAllele(type).getAlleleName();

            source.sendSuccess(
                    () -> Component.literal(message),
                    false
            );
        }

        return types.length;
    }
}

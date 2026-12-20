
package dragonshoard.arboretum.lepidopterology.commands;

import java.util.List;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;

import dragonshoard.arboretum.lepidopterology.entities.EntityButterfly;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public class CommandButterfly {

    private CommandButterfly() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("forestry")
                        .then(Commands.literal("butterfly")
                                .then(CommandButterflyKill.register()))
        );

        dispatcher.register(
                Commands.literal("bfly")
                        .then(CommandButterflyKill.register())
        );
    }

    public static class CommandButterflyKill {

        private CommandButterflyKill() {
        }

        private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> register() {
            return Commands.literal("kill")
                    .requires(source -> source.hasPermission(2))
                    .executes(context -> execute(context.getSource()));
        }

        private static int execute(CommandSourceStack source) {
            ServerLevel level = source.getLevel();

            List<EntityButterfly> butterflies = level.getEntitiesOfClass(
                    EntityButterfly.class,
                    level.getWorldBorder().getCollisionShape().bounds(),
                    EntityButterfly::isAlive
            );

            int killCount = 0;

            for (EntityButterfly butterfly : butterflies) {
                butterfly.discard();
                killCount++;
            }

            final int totalKilled = killCount;

            source.sendSuccess(
                    () -> Component.translatable(
                            "for.chat.command.dragonshoard.arboretum.butterfly.kill.response",
                            totalKilled
                    ),
                    true
            );

            return Command.SINGLE_SUCCESS;
        }
    }
}

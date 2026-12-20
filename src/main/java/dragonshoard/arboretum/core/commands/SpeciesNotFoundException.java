package dragonshoard.arboretum.core.commands;

import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import net.minecraft.network.chat.Component;

public final class SpeciesNotFoundException {

    public static final DynamicCommandExceptionType TYPE =
            new DynamicCommandExceptionType(name ->
                    Component.translatable(
                            "for.chat.command.dragonshoard.arboretum.species.not_found",
                            name
                    )
            );

    private SpeciesNotFoundException() {
    }
}
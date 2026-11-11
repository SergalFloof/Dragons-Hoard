package dragonshoard.forestry.core.commands;

import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import net.minecraft.network.chat.Component;

import dragonshoard.forestry.api.genetics.IAlleleSpecies;

public final class TemplateNotFoundException {

    public static final DynamicCommandExceptionType TYPE =
            new DynamicCommandExceptionType(value -> {
                Object[] details = (Object[]) value;

                return Component.literal(
                        "Could not find template for species "
                                + details[0]
                                + " with UID "
                                + details[1]
                );
            });

    private TemplateNotFoundException() {
    }

    public static com.mojang.brigadier.exceptions.CommandSyntaxException create(
            IAlleleSpecies species
    ) {
        return TYPE.create(new Object[] {
                species.getAlleleName(),
                species.getUID()
        });
    }
}
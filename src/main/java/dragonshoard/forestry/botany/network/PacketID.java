package dragonshoard.forestry.botany.network;


import dragonshoard.binnie.core.network.IPacketID;
import dragonshoard.binnie.core.network.packet.MessageBinnie;
import dragonshoard.binnie.core.network.packet.MessageNBT;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.forestry.api.genetics.AlleleManager;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public enum PacketID implements IPacketID {
    FIELDKIT;

    @Override
    public void onMessage(
            MessageBinnie message,
            Supplier<NetworkEvent.Context> contextSupplier
    ) {
        NetworkEvent.Context context = contextSupplier.get();

        if (this == FIELDKIT
                && context.getDirection().getReceptionSide().isClient()) {

            MessageNBT packet = new MessageNBT(message);
            CompoundTag data = packet.getTagCompound();

            context.enqueueWork(() -> onUseFieldKit(data));
        }

        context.setPacketHandled(true);
    }

    public void onUseFieldKit(CompoundTag data) {
        if (data == null) {
            return;
        }

        String info = "";

        if (data.isEmpty()) {
            info = Translator.translateToLocal("botany.flowers.species.not.discover");
        } else {
            IAlleleFlowerSpecies primary =
                    (IAlleleFlowerSpecies) AlleleManager.alleleRegistry
                            .getAllele(data.getString("Species"));

            IAlleleFlowerSpecies secondary =
                    (IAlleleFlowerSpecies) AlleleManager.alleleRegistry
                            .getAllele(data.getString("Species2"));

            float age = data.getFloat("Age");

            EnumFlowerColor color1 =
                    EnumFlowerColor.get(data.getShort("Colour"));

            EnumFlowerColor color2 =
                    EnumFlowerColor.get(data.getShort("Colour2"));

            if (primary == null || secondary == null) {
                return;
            }

            info += Translator.translateToLocal("botany.flowers.fielkit.a");

            if (age < 0.25F && age != 0.0F) {
                info += " " + Translator.translateToLocal("botany.flowers.fielkit.young");
            } else if (age < 0.75F && age != 0.0F) {
                info += " " + Translator.translateToLocal("botany.flowers.fielkit.mature");
            } else if (age >= 0.75F) {
                info += " " + Translator.translateToLocal("botany.flowers.fielkit.old");
            }

            if (color1 == color2) {
                info += " " + color1.getFlowerColorAllele().getAlleleName();
            } else {
                info += " " + color1.getFlowerColorAllele().getAlleleName()
                        + " & "
                        + color2.getFlowerColorAllele().getAlleleName();
            }

            if (primary == secondary) {
                info += " " + primary.getAlleleName();
            } else {
                info += " " + primary.getAlleleName()
                        + "-"
                        + secondary.getAlleleName()
                        + " "
                        + Translator.translateToLocal("botany.flowers.species.hybrid");
            }

            if (age == 0.0F) {
                info += " " + Translator.translateToLocal("botany.flowers.species.germling");
            }

            if (data.getBoolean("Wilting")) {
                info += ". " + Translator.translateToLocal("botany.flowers.species.wilting");
            }
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player != null) {
            minecraft.player.displayClientMessage(
                    Component.literal(info),
                    false
            );
        }
    }
}
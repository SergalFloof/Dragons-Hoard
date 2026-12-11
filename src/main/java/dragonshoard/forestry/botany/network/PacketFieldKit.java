
package dragonshoard.forestry.botany.network;

import java.io.IOException;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;


import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.botany.genetics.IAlleleFlowerSpecies;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.core.utils.Translator;

public class PacketFieldKit extends ForestryPacket
        implements IForestryPacketClient {

    private final CompoundTag data;

    public PacketFieldKit(CompoundTag data) {
        this.data = data.copy();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.FIELD_KIT;
    }

    @Override
    protected void writeData(PacketBufferForestry buffer) {
        buffer.writeNbt(data);
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(
                PacketBufferForestry buffer,
                Player player
        ) throws IOException {
            CompoundTag data = buffer.readNbt();

            if (data != null) {
                onUseFieldKit(data);
            }
        }

        private void onUseFieldKit(CompoundTag data) {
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

                info += Translator.translateToLocal("botany.flowers.fieldkit.a");

                if (age < 0.25F && age != 0.0F) {
                    info += " " + Translator.translateToLocal("botany.flowers.fieldkit.young");
                } else if (age < 0.75F && age != 0.0F) {
                    info += " " + Translator.translateToLocal("botany.flowers.fieldkit.mature");
                } else if (age >= 0.75F) {
                    info += " " + Translator.translateToLocal("botany.flowers.fieldkit.old");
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
}

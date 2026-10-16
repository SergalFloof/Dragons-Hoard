package dragonshoard.cmd;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import dragonshoard.config.CMDConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

public class PacketRecordCraft {

    private static final int MAX_RECORDS = 4096;
    private static final int MAX_LINES_PER_RECORD = 4096;

    private boolean craftingEnabled;
    private List<String> recordNames;
    private List<List<String>> lines;

    public PacketRecordCraft(
            List<String> recordNames,
            List<List<String>> lines) {

        this(
                CMDConfig.ENABLE_DISCS_CRAFTING.get(),
                recordNames,
                lines
        );
    }

    public PacketRecordCraft(
            boolean craftingEnabled,
            List<String> recordNames,
            List<List<String>> lines) {

        this.craftingEnabled = craftingEnabled;
        this.recordNames = new ArrayList<>(recordNames);
        this.lines = new ArrayList<>();

        for (List<String> recordLines : lines) {
            this.lines.add(new ArrayList<>(recordLines));
        }
    }

    public PacketRecordCraft(FriendlyByteBuf buffer) {
        craftingEnabled = buffer.readBoolean();

        recordNames = new ArrayList<>();
        lines = new ArrayList<>();

        int recordCount = buffer.readVarInt();

        if (recordCount < 0 || recordCount > MAX_RECORDS) {
            throw new IllegalArgumentException(
                    "Invalid custom disc record count: " + recordCount
            );
        }

        for (int i = 0; i < recordCount; i++) {
            recordNames.add(buffer.readUtf(32767));

            int lineCount = buffer.readVarInt();

            if (lineCount < 0 || lineCount > MAX_LINES_PER_RECORD) {
                throw new IllegalArgumentException(
                        "Invalid custom disc line count: " + lineCount
                );
            }

            List<String> recordLines = new ArrayList<>();

            for (int j = 0; j < lineCount; j++) {
                recordLines.add(buffer.readUtf(32767));
            }

            lines.add(recordLines);
        }
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(craftingEnabled);
        buffer.writeVarInt(recordNames.size());

        for (int i = 0; i < recordNames.size(); i++) {
            buffer.writeUtf(recordNames.get(i));

            List<String> recordLines = i < lines.size()
                    ? lines.get(i)
                    : List.of();

            buffer.writeVarInt(recordLines.size());

            for (String line : recordLines) {
                buffer.writeUtf(line);
            }
        }
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> handleOnClient());

        context.setPacketHandled(true);
    }

    private void handleOnClient() {
        RecipeDiscs.serverRecipes.clear();

        // A multiplayer server controls which recipes are available.
        RecipeDiscs.allowSingleplayerRecipes = false;

        if (!craftingEnabled) {
            return;
        }

        int count = Math.min(recordNames.size(), lines.size());

        for (int recordIndex = 0; recordIndex < count; recordIndex++) {
            ItemCustomRecord disc = findDisc(recordNames.get(recordIndex));

            if (disc == null) {
                continue;
            }

            RecordCraft.CraftItem[][] craft =
                    new RecordCraft.CraftItem[3][3];

            int x = 0;
            int y = 0;
            boolean inCraft = false;

            for (String line : lines.get(recordIndex)) {
                if (!inCraft && line.equals("craft_start")) {
                    inCraft = true;
                    x = 0;
                    y = 0;
                    continue;
                }

                if (inCraft && line.equals("craft_end")) {
                    RecipeDiscs.addCraft(craft, disc, true);

                    inCraft = false;
                    craft = new RecordCraft.CraftItem[3][3];
                    continue;
                }

                if (!inCraft || y >= 3) {
                    continue;
                }

                if (!line.isEmpty()) {
                    ParsedIngredient parsed = parseIngredient(line);

                    if (parsed != null) {
                        craft[x][y] = parsed.metadata == null
                                ? new RecordCraft.CraftItem(parsed.item)
                                : new RecordCraft.CraftItem(
                                        parsed.item,
                                        parsed.metadata
                                );
                    }
                }

                x++;

                if (x == 3) {
                    x = 0;
                    y++;
                }
            }
        }
    }

    private static ItemCustomRecord findDisc(String displayName) {
        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            if (item instanceof ItemCustomRecord disc
                    && disc.getSongDisplayName().equals(displayName)) {
                return disc;
            }
        }

        return null;
    }

    private static ParsedIngredient parseIngredient(String ingredient) {
        String itemId = ingredient;
        Integer metadata = null;

        int lastColon = ingredient.lastIndexOf(':');

        if (lastColon >= 0 && lastColon < ingredient.length() - 1) {
            String possibleMetadata = ingredient.substring(lastColon + 1);

            try {
                metadata = Integer.parseInt(possibleMetadata);
                itemId = ingredient.substring(0, lastColon);
            } catch (NumberFormatException ignored) {
                // The final segment is part of the item ID.
            }
        }

        // Legacy definitions such as "stone" and "stone:2"
        // default to the Minecraft namespace.
        if (!itemId.contains(":")) {
            itemId = "minecraft:" + itemId;
        }

        ResourceLocation id = ResourceLocation.tryParse(itemId);

        if (id == null) {
            return null;
        }

        Item item = ForgeRegistries.ITEMS.getValue(id);

        if (item == null || item == net.minecraft.world.item.Items.AIR) {
            return null;
        }

        return new ParsedIngredient(item, metadata);
    }

    private static class ParsedIngredient {
        private final Item item;
        private final Integer metadata;

        private ParsedIngredient(Item item, Integer metadata) {
            this.item = item;
            this.metadata = metadata;
        }
    }
}
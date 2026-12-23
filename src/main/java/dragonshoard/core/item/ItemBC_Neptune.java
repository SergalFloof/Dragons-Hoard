package buildcraft.lib.item;

import net.minecraft.world.item.Item;

public class ItemBC_Neptune extends Item {

    private final String id;

    public ItemBC_Neptune(String id) {
        super(new Item.Properties());

        this.id = id;
    }

    public String id() {
        return id;
    }
}
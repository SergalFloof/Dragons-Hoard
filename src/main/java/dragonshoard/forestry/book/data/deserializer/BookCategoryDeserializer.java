package dragonshoard.forestry.book.data.deserializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.lang.reflect.Type;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.book.BookCategory;
import dragonshoard.forestry.core.utils.JsonUtil;

@OnlyIn(Dist.CLIENT)
public class BookCategoryDeserializer implements JsonDeserializer<BookCategory> {

    @Override
    public BookCategory deserialize(
            JsonElement json,
            Type typeOfT,
            JsonDeserializationContext context) {

        JsonObject object = json.getAsJsonObject();

        String name = object.get("name").getAsString();

        ItemStack stack = JsonUtil.deserializeItemStack(
                object.getAsJsonObject("icon"),
                ItemStack.EMPTY
        );

        BookCategory category = new BookCategory(name);
        category.setStack(stack);

        return category;
    }
}
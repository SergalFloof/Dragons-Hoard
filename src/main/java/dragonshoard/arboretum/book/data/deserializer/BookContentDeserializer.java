package dragonshoard.arboretum.book.data.deserializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import dragonshoard.arboretum.api.book.BookContent;
import dragonshoard.arboretum.book.BookLoader;
import dragonshoard.arboretum.book.data.content.TextContent;

import java.lang.reflect.Type;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BookContentDeserializer implements JsonDeserializer<BookContent> {

    @Override
    public BookContent deserialize(
            JsonElement json,
            Type typeOfT,
            JsonDeserializationContext context) {

        JsonObject object = json.getAsJsonObject();

        String type = object.has("type")
                ? object.get("type").getAsString()
                : "text";

        Class<? extends BookContent> typeClass = BookLoader.INSTANCE.getContentType(type);

        BookContent content = context.deserialize(
                object,
                typeClass != null ? typeClass : TextContent.class
        );

        content.type = type;

        if (content.getDataClass() != null) {
            content.data = context.deserialize(object, content.getDataClass());
        }

        content.onDeserialization();

        return content;
    }
}
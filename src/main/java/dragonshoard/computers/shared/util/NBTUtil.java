package dragonshoard.computers.shared.util;

import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.HashMap;
import java.util.Map;

public class NBTUtil
{
    private static Tag toNBTTag(Object object)
    {
        if (object == null)
        {
            return null;
        }

        if (object instanceof Boolean value)
        {
            return ByteTag.valueOf((byte) (value ? 1 : 0));
        }
        else if (object instanceof Number value)
        {
            return DoubleTag.valueOf(value.doubleValue());
        }
        else if (object instanceof String value)
        {
            return StringTag.valueOf(value);
        }
        else if (object instanceof Map<?, ?> map)
        {
            CompoundTag nbt = new CompoundTag();
            int index = 0;

            for (Map.Entry<?, ?> entry : map.entrySet())
            {
                Tag key = toNBTTag(entry.getKey());
                Tag value = toNBTTag(entry.getValue());

                if (key != null && value != null)
                {
                    nbt.put("k" + index, key);
                    nbt.put("v" + index, value);
                    index++;
                }
            }

            nbt.putInt("len", index);
            return nbt;
        }

        return null;
    }

    public static CompoundTag encodeObjects(Object[] objects)
    {
        if (objects != null && objects.length > 0)
        {
            CompoundTag nbt = new CompoundTag();

            nbt.putInt("len", objects.length);

            for (int i = 0; i < objects.length; i++)
            {
                Tag tag = toNBTTag(objects[i]);

                if (tag != null)
                {
                    nbt.put(Integer.toString(i), tag);
                }
            }

            return nbt;
        }

        return null;
    }

    private static Object fromNBTTag(Tag tag)
    {
        if (tag == null)
        {
            return null;
        }

        switch (tag.getId())
        {
            case Tag.TAG_BYTE:
            {
                return ((ByteTag) tag).getAsByte() > 0;
            }

            case Tag.TAG_DOUBLE:
            {
                return ((DoubleTag) tag).getAsDouble();
            }

            case Tag.TAG_STRING:
            {
                return tag.getAsString();
            }

            case Tag.TAG_COMPOUND:
            {
                CompoundTag compound = (CompoundTag) tag;
                int length = compound.getInt("len");

                Map<Object, Object> map = new HashMap<>(Math.max(0, length));

                for (int i = 0; i < length; i++)
                {
                    Object key = fromNBTTag(compound.get("k" + i));
                    Object value = fromNBTTag(compound.get("v" + i));

                    if (key != null && value != null)
                    {
                        map.put(key, value);
                    }
                }

                return map;
            }

            default:
                return null;
        }
    }

    public static Object[] decodeObjects(CompoundTag tagCompound)
    {
        if (tagCompound == null)
        {
            return null;
        }

        int length = tagCompound.getInt("len");

        if (length > 0)
        {
            Object[] objects = new Object[length];

            for (int i = 0; i < length; i++)
            {
                String key = Integer.toString(i);

                if (tagCompound.contains(key))
                {
                    objects[i] = fromNBTTag(tagCompound.get(key));
                }
            }

            return objects;
        }

        return null;
    }
}
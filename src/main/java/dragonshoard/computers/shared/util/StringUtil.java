package dragonshoard.computers.shared.util;

import net.minecraft.client.resources.language.I18n;

public class StringUtil
{
    public static String normaliseLabel(String label)
    {
        if (label == null) return null;

        int length = Math.min(32, label.length());
        StringBuilder builder = new StringBuilder(length);

        for (int i = 0; i < length; i++)
        {
            char c = label.charAt(i);

            if ((c >= ' ' && c <= '~')
                || (c >= 161 && c <= 172)
                || (c >= 174 && c <= 255))
            {
                builder.append(c);
            }
            else
            {
                builder.append('?');
            }
        }

        return builder.toString();
    }

    /**
     * Translates a Stat name.
     */
    public static String translateToLocal(String key)
    {
        return I18n.get(key);
    }

    /**
     * Translates a Stat name with format arguments.
     */
    public static String translateToLocalFormatted(
        String key,
        Object... format
    )
    {
        return I18n.get(key, format);
    }

    public static byte[] encodeString(String string)
    {
        byte[] chars = new byte[string.length()];

        for (int i = 0; i < chars.length; ++i)
        {
            char c = string.charAt(i);
            chars[i] = c < 256 ? (byte) c : 63;
        }

        return chars;
    }
}
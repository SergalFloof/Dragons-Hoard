
package dragonshoard.forestry.core.utils;

import net.minecraftforge.fml.InterModComms;

public class IMCUtil {

    public static String getInvalidIMCMessageText(InterModComms.IMCMessage message) {
        Object messageValue = message.messageSupplier().get();

        String value = messageValue != null
                ? messageValue.toString()
                : "";

        return String.format(
                "Received an invalid '%s' request '%s' from mod '%s'. Please contact the author and report this issue.",
                message.method(),
                value,
                message.senderModId()
        );
    }

    public static void logInvalidIMCMessage(InterModComms.IMCMessage message) {
        String invalidIMCMessageText = getInvalidIMCMessageText(message);
        Log.warning(invalidIMCMessageText);
    }
}

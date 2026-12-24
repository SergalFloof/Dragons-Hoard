
package dragonshoard.core.expression;

import java.util.ArrayList;
import java.util.List;

public class TokenizerDefaults {

    private static final String[] MATH_OPS_2_CHAR = {
            "||", "&&", "<=", ">=", "==", "!=", "<<", ">>"
    };

    public static final Tokenizer.ITokenizerGobbler GOBBLER_QUOTE;
    public static final Tokenizer.ITokenizerGobbler GOBBLER_MATH_OPERATOR;
    public static final Tokenizer.ITokenizerGobbler GOBBLER_HEXADECIMAL;
    public static final Tokenizer.ITokenizerGobbler GOBBLER_NUMBER;
    public static final Tokenizer.ITokenizerGobbler GOBBLER_WORD;
    public static final Tokenizer.ITokenizerGobbler GOBBLER_NON_WHITESPACE;

    public static final Tokenizer.ITokenizerGobbler GOBBLER_DISCARD =
            context -> Tokenizer.ResultDiscard.SINGLE;

    static {
        GOBBLER_QUOTE = context -> {
            int length = 1;
            char type = context.getCharAt(0);

            if (type != '\'' && type != '"') {
                return Tokenizer.ResultSpecific.IGNORE;
            }

            while (true) {
                char character = context.getCharAt(length);

                if (character == '\\') {
                    length++;
                } else {
                    if (character == type) {
                        return new Tokenizer.ResultConsume(length + 1);
                    }

                    if (character == '\n') {
                        return new Tokenizer.ResultInvalid(length + 1);
                    }
                }

                length++;
            }
        };

        GOBBLER_MATH_OPERATOR = context -> {
            String possible = context.get(2);

            for (String operator : MATH_OPS_2_CHAR) {
                if (operator.equals(possible)) {
                    return Tokenizer.ResultConsume.TWO;
                }
            }

            return Tokenizer.ResultSpecific.IGNORE;
        };

        GOBBLER_HEXADECIMAL = context -> {
            if (!"0x".equals(context.get(2))) {
                return Tokenizer.ResultSpecific.IGNORE;
            }

            int size = 2;

            while (true) {
                char character = context.getCharAt(size);

                if (character == '_'
                        || (character >= '0' && character <= '9')
                        || (character >= 'a' && character <= 'f')
                        || (character >= 'A' && character <= 'F')) {
                    size++;
                } else {
                    break;
                }
            }

            if (size > 2) {
                return new Tokenizer.ResultConsume(size);
            }

            return Tokenizer.ResultSpecific.IGNORE;
        };

        GOBBLER_NUMBER = context -> {
            int index = 0;
            int dot = -1;

            while (true) {
                char character = context.getCharAt(index);

                if (character == '.') {
                    if (dot >= 0) {
                        break;
                    }

                    dot = index;
                } else if (!Character.isDigit(character)) {
                    break;
                }

                index++;
            }

            if (index == 0) {
                return Tokenizer.ResultSpecific.IGNORE;
            }

            boolean digitsBeforeDot = dot > 0;
            boolean digitsAfterDot = index > dot + 1;

            if (digitsBeforeDot && digitsAfterDot) {
                return new Tokenizer.ResultConsume(index);
            }

            if (digitsBeforeDot) {
                return new Tokenizer.ResultConsume(index - 1);
            }

            if (digitsAfterDot) {
                return new Tokenizer.ResultConsume(index);
            }

            return Tokenizer.ResultSpecific.IGNORE;
        };

        GOBBLER_WORD = context -> {
            int index = 0;

            while (true) {
                char character = context.getCharAt(index);

                boolean invalidCharacter = index == 0
                        ? character == '.' || !Character.isJavaIdentifierStart(character)
                        : !Character.isJavaIdentifierPart(character);

                if (invalidCharacter) {
                    break;
                }

                index++;
            }

            if (index == 0) {
                return Tokenizer.ResultSpecific.IGNORE;
            }

            return new Tokenizer.ResultConsume(index);
        };

        GOBBLER_NON_WHITESPACE = context -> {
            char character = context.getCharAt(0);

            if (character == '\n' || Character.isWhitespace(character)) {
                return Tokenizer.ResultSpecific.IGNORE;
            }

            return Tokenizer.ResultConsume.ONE;
        };
    }

    public static List<Tokenizer.ITokenizerGobbler> createParts() {
        List<Tokenizer.ITokenizerGobbler> list = new ArrayList<>();

        list.add(GOBBLER_QUOTE);
        list.add(GOBBLER_MATH_OPERATOR);
        list.add(GOBBLER_HEXADECIMAL);
        list.add(GOBBLER_NUMBER);
        list.add(GOBBLER_WORD);
        list.add(GOBBLER_NON_WHITESPACE);
        list.add(GOBBLER_DISCARD);

        return list;
    }

    public static Tokenizer createTokenizer() {
        return new Tokenizer(createParts());
    }
}

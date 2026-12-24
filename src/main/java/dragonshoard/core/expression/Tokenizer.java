package dragonshoard.core.expression;

import dragonshoard.core.expression.api.InvalidExpressionException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

public class Tokenizer {
    public static final char END_OF_LINE = '\n';

    private final List<ITokenizerGobbler> tokenizers;

    public Tokenizer(List<ITokenizerGobbler> tokenizers) {
        this.tokenizers = new ArrayList<>(tokenizers);
    }

    public Tokenizer(ITokenizerGobbler... tokenizers) {
        this(Arrays.asList(tokenizers));
    }

    public String[] tokenize(String src) throws InvalidExpressionException {
        return tokenizeInternal(src, (str, gobbler) -> str, new String[0]);
    }

    public Token[] tokenizeWithInfo(String src) throws InvalidExpressionException {
        return tokenizeInternal(src, Token::new, new Token[0]);
    }

    private <T> T[] tokenizeInternal(
            String src, BiFunction<String, ITokenizerGobbler, T> fn, T[] array)
            throws InvalidExpressionException {
        List<T> tokens = new ArrayList<>();

        int index = 0;
        while (index < src.length()) {
            int contextStart = index;
            ITokenizingContext context = ITokenizingContext.createFromString(contextStart, src);
            boolean consumed = false;

            for (ITokenizerGobbler tokenizer : this.tokenizers) {
                TokenResult result = tokenizer.tokenizePart(context);
                if (result == ResultSpecific.IGNORE) {
                    continue;
                }
                if (result == ResultSpecific.INVALID) {
                    throw new InvalidExpressionException(
                            "Invalid src \"" + context.get(10).replace("\n", "\\n") + "\"");
                }
                if (result instanceof ResultInvalid) {
                    throw new InvalidExpressionException(
                            "Invalid src \"" + context
                                    .get(((ResultInvalid) result).length).replace("\n", "\\n") + "\"");
                }

                if (result instanceof ResultDiscard) {
                    index += ((ResultDiscard) result).length;
                    consumed = true;
                    break;
                }
                if (result instanceof ResultConsume) {
                    int consumedLength = ((ResultConsume) result).length;
                    String tokenText = context.get(consumedLength);
                    tokens.add(fn.apply(tokenText, tokenizer));
                    index += consumedLength;
                    consumed = true;
                    break;
                }
            }

            if (!consumed) {
                throw new InvalidExpressionException("Did not consume:" + context.get(50));
            }
        }

        return tokens.toArray(array);
    }

    @FunctionalInterface
    public interface ITokenizingContext {
        String get(int start, int end);

        default String get(int length) {
            return get(0, length);
        }

        default char getCharAt(int relativeIndex) {
            return get(relativeIndex, relativeIndex + 1).charAt(0);
        }

        static ITokenizingContext createFromString(String src) {
            return createFromString(0, src);
        }

        static ITokenizingContext createFromString(int contextStart, String src) {
            return (relativeStart, relativeEnd) -> {
                int start = contextStart + relativeStart;
                int end = contextStart + relativeEnd;
                int stringEnd = src.length();
                StringBuilder result = new StringBuilder(src.substring(start, Math.min(end, stringEnd)));
                while (result.length() < end - start) {
                    result.append('\n');
                }
                return result.toString();
            };
        }
    }

    @FunctionalInterface
    public interface ITokenizerGobbler {
        TokenResult tokenizePart(ITokenizingContext context);
    }

    public interface TokenResult {
    }

    public enum ResultSpecific implements TokenResult {
        IGNORE,
        INVALID
    }

    public static class ResultInvalid implements TokenResult {
        public final int length;

        public ResultInvalid(int length) {
            this.length = length;
        }
    }

    public static class ResultConsume implements TokenResult {
        public static final ResultConsume ONE = new ResultConsume(1);
        public static final ResultConsume TWO = new ResultConsume(2);

        public final int length;

        public ResultConsume(int length) {
            this.length = length;
        }
    }

    public static class ResultDiscard implements TokenResult {
        public static final ResultDiscard SINGLE = new ResultDiscard(1);

        public final int length;

        public ResultDiscard(int length) {
            this.length = length;
        }
    }

    public static final class Token {
        public final String text;
        public final ITokenizerGobbler gobbler;

        public Token(String text, ITokenizerGobbler gobbler) {
            this.text = text;
            this.gobbler = gobbler;
        }
    }
}

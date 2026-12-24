package dragonshoard.core.expression;

import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.api.NodeTypes;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;

public final class FunctionSignature {
    private static final Tokenizer FUNCTION_TOKENIZER = new Tokenizer(new Tokenizer.ITokenizerGobbler[] {
            TokenizerDefaults.GOBBLER_WORD,
            TokenizerDefaults.GOBBLER_NON_WHITESPACE,
            TokenizerDefaults.GOBBLER_DISCARD
    });

    public final String name;
    public final Argument[] args;

    @Nullable
    public final String func;

    public FunctionSignature(String name, Argument[] args, String func) {
        this.name = name;
        this.args = args;
        this.func = func;
    }

    public static FunctionSignature parse(String description) throws InvalidExpressionException {
        try {
            return parse0(description);
        } catch (InvalidExpressionException exception) {
            throw new InvalidExpressionException("Invalid function signature '" + description + "'", exception);
        } catch (IllegalStateException exception) {
            throw new IllegalStateException("Very badly broken function signature '" + description + "'", exception);
        }
    }

    private static FunctionSignature parse0(String description) throws InvalidExpressionException {
        Tokenizer tokenizer = FUNCTION_TOKENIZER;
        String name = null;
        List<Argument> arguments = new ArrayList<>();
        int state = 0;
        Class<?> argumentType = null;

        for (Tokenizer.Token token : tokenizer.tokenizeWithInfo(description)) {
            if (name == null) {
                if (token.gobbler == TokenizerDefaults.GOBBLER_WORD) {
                    name = token.text;
                } else {
                    throw new InvalidExpressionException(
                            "Expected to find a name, but actually found " + token.text);
                }
                continue;
            }

            switch (state) {
                case 0:
                    if ("(".equals(token.text)) {
                        state = 1;
                        break;
                    }
                    throw new InvalidExpressionException("Expected '(', but found " + token.text);
                case 1:
                    if (")".equals(token.text)) {
                        state = 5;
                        break;
                    }
                    state = 2;
                    // Fall through to parse the first argument type.
                case 2:
                    argumentType = NodeTypes.parseType(token.text);
                    state = 3;
                    break;
                case 3:
                    if (token.gobbler == TokenizerDefaults.GOBBLER_WORD) {
                        arguments.add(new Argument(token.text, argumentType));
                        state = 4;
                        break;
                    }
                    throw new InvalidExpressionException(
                            "Expected to find a name, but actually found " + token.text);
                case 4:
                    if (",".equals(token.text)) {
                        state = 2;
                        break;
                    }
                    if (")".equals(token.text)) {
                        state = 5;
                        break;
                    }
                    throw new InvalidExpressionException(
                            "Expected to find either ',' or ')', but found '" + token.text + "'");
                case 5:
                    if ("{".equals(token.text)) {
                        state = 6;
                        break;
                    }
                    throw new InvalidExpressionException(
                            "Expected to find either the end of the function signature, or a '{', but found '"
                                    + token.text + "'");
                default:
                    throw new IllegalStateException("Unknown state " + state + "!");
            }
        }

        Argument[] parsedArguments = arguments.toArray(new Argument[0]);
        if (state == 5) {
            return new FunctionSignature(name, parsedArguments, null);
        }
        if (state == 6) {
            int openIndex = description.indexOf("{");
            int closeIndex = description.lastIndexOf("}");
            if (!description.trim().endsWith("}")) {
                throw new InvalidExpressionException("Expected to find '}' at the end of the function!");
            }
            return new FunctionSignature(
                    name, parsedArguments, description.substring(openIndex + 1, closeIndex));
        }
        throw new InvalidExpressionException("Missing more tokens!");
    }
}

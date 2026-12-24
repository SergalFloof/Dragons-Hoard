package dragonshoard.core.expression.api;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

public interface IExpressionNode {
    default IExpressionNode inline() {
        return this;
    }

    String evaluateAsString();

    @FunctionalInterface
    interface INodeDouble extends IExpressionNode, DoubleSupplier {
        @Override
        default INodeDouble inline() {
            return this;
        }

        @Override
        default String evaluateAsString() {
            return Double.toString(evaluate());
        }

        @Override
        default double getAsDouble() {
            return evaluate();
        }

        double evaluate();
    }

    @FunctionalInterface
    interface INodeLong extends IExpressionNode, LongSupplier, IntSupplier {
        @Override
        default INodeLong inline() {
            return this;
        }

        @Override
        default String evaluateAsString() {
            return Long.toString(evaluate());
        }

        @Override
        default long getAsLong() {
            return evaluate();
        }

        @Override
        default int getAsInt() {
            return (int) evaluate();
        }

        long evaluate();
    }

    @FunctionalInterface
    interface INodeBoolean extends IExpressionNode, BooleanSupplier {
        @Override
        default INodeBoolean inline() {
            return this;
        }

        @Override
        default String evaluateAsString() {
            return Boolean.toString(evaluate());
        }

        @Override
        default boolean getAsBoolean() {
            return evaluate();
        }

        boolean evaluate();
    }

    interface INodeObject<T> extends IExpressionNode, Supplier<T> {
        @Override
        default INodeObject<T> inline() {
            return this;
        }

        @Override
        default String evaluateAsString() {
            return evaluate().toString();
        }

        @Override
        default T get() {
            return evaluate();
        }

        static <T> INodeObject<T> create(Class<T> type, Supplier<T> supplier) {
            return new INodeObject<T>() {
                @Override
                public T evaluate() {
                    return supplier.get();
                }

                @Override
                public Class<T> getType() {
                    return type;
                }
            };
        }

        T evaluate();

        Class<T> getType();
    }

    @FunctionalInterface
    interface INodeString extends INodeObject<String> {
        @Override
        default Class<String> getType() {
            return String.class;
        }
    }
}

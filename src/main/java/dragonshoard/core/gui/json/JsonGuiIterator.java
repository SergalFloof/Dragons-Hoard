
package dragonshoard.core.gui.json;

import java.util.Map;

import javax.annotation.Nullable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import dragonshoard.core.expression.FunctionContext;
import dragonshoard.core.expression.GenericExpressionCompiler;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.expression.api.InvalidExpressionException;
import dragonshoard.core.expression.node.value.NodeVariableLong;

import net.minecraft.util.GsonHelper;

public class JsonGuiIterator {

    public final String name;
    public final String start;
    public final String step;
    public final String shouldContinue;

    @Nullable
    public final JsonGuiIterator childIterator;

    public JsonGuiIterator(JsonElement element) {
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();

            this.name = GsonHelper.getAsString(object, "name", "index");
            this.start = GsonHelper.getAsString(object, "start", "0");
            this.step = GsonHelper.getAsString(object, "step");

            if (object.has("while")) {
                this.shouldContinue = GsonHelper.getAsString(object, "while");
            } else {
                String end = GsonHelper.getAsString(object, "end");

                this.shouldContinue =
                        "step > 0 ? ($name <= $end) : ($name >= $end)"
                                .replace("$end", end)
                                .replace("$name", this.name);
            }

            this.childIterator = object.has("iterator")
                    ? new JsonGuiIterator(object.get("iterator"))
                    : null;

        } else if (element.isJsonPrimitive()
                && element.getAsJsonPrimitive().isString()) {

            String iter = element.getAsString();
            int equals = iter.indexOf('=');

            if (equals < 0) {
                throw new JsonSyntaxException(
                        "Invalid iterator expression: " + iter
                );
            }

            this.name = iter.substring(0, equals).trim();

            String bounds = iter.substring(equals + 1).trim();
            int comma = bounds.indexOf(',');

            if (comma < 0 || bounds.length() < 3) {
                throw new JsonSyntaxException(
                        "Invalid iterator bounds: " + bounds
                );
            }

            this.start = bounds.substring(1, comma).replace(" ", "");

            String end = bounds.substring(comma + 1)
                    .trim()
                    .replace(" ", "");

            try {
                int startValue = Integer.parseInt(this.start)
                        + (this.start.startsWith("(") ? 1 : 0);

                int endValue = Integer.parseInt(
                        end.substring(0, end.length() - 1)
                ) - (end.endsWith(")") ? 1 : 0);

                if (startValue < endValue) {
                    this.step = "1";
                    this.shouldContinue = this.name + " <= " + endValue;
                } else if (startValue > endValue) {
                    this.step = "-1";
                    this.shouldContinue = this.name + " >= " + endValue;
                } else {
                    throw new JsonSyntaxException(
                            "Don't iterate statically from a value to itself!"
                    );
                }

            } catch (NumberFormatException exception) {
                throw new JsonSyntaxException(exception);
            }

            this.childIterator = null;

        } else {
            throw new JsonSyntaxException(
                    "Expected an object or a string, got " + element
            );
        }
    }

    public class ResolvedIterator {

        public final long valStart;

        public final IExpressionNode.INodeLong valStep;

        public final IExpressionNode.INodeBoolean valShouldContinue;

        public final NodeVariableLong value;

        private int count = 0;

        @Nullable
        public final ResolvedIterator child;

        public ResolvedIterator(FunctionContext context) {
            try {
                this.valStart = GenericExpressionCompiler
                        .compileExpressionLong(
                                JsonGuiIterator.this.start,
                                context
                        )
                        .evaluate();

                context = new FunctionContext("Iterator", context);

                context.putConstantLong("start", this.valStart);

                this.value = context.putVariableLong(
                        JsonGuiIterator.this.name
                );

                this.value.value = this.valStart;

                this.valStep = GenericExpressionCompiler
                        .compileExpressionLong(
                                JsonGuiIterator.this.step,
                                context
                        );

                context.putVariable("step", this.valStep);

                this.valShouldContinue = GenericExpressionCompiler
                        .compileExpressionBoolean(
                                JsonGuiIterator.this.shouldContinue,
                                context
                        );

            } catch (InvalidExpressionException exception) {
                throw new JsonSyntaxException(
                        "Invalid iterator!",
                        exception
                );
            }

            this.child = JsonGuiIterator.this.childIterator == null
                    ? null
                    : JsonGuiIterator.this.childIterator
                            .new ResolvedIterator(context);
        }

        public boolean start() {
            this.value.value = this.valStart;

            boolean canIterate = this.valShouldContinue.evaluate();

            if (this.child != null) {
                canIterate &= this.child.start();
            }

            return canIterate;
        }

        public boolean iterate() {
            this.count++;

            if (this.count > 1000) {
                throw new JsonSyntaxException(
                        "Too many total iterations (max 1000)!"
                );
            }

            ResolvedIterator childIterator = this.child;

            if (childIterator != null) {
                if (!childIterator.iterate()) {
                    return false;
                }

                childIterator.value.value = childIterator.valStart;
            }

            long stepValue = this.valStep.evaluate();

            if (stepValue == 0L) {
                throw new JsonSyntaxException("Step was 0!");
            }

            this.value.value += stepValue;

            return !this.valShouldContinue.evaluate();
        }

        private JsonGuiIterator getJson() {
            return JsonGuiIterator.this;
        }

        public void putProperties(
                FunctionContext context,
                Map<String, String> properties
        ) {
            ResolvedIterator iterator = this;

            while (iterator != null) {
                String name = iterator.getJson().name;

                context.putConstantLong(name, iterator.value.value);

                properties.put(
                        name,
                        iterator.value.evaluateAsString()
                );

                iterator = iterator.child;
            }
        }
    }
}

package dragonshoard.core.expression;

import dragonshoard.core.expression.api.IConstantNode;
import dragonshoard.core.expression.api.IExpressionNode;

import java.util.function.BiFunction;
import java.util.function.Function;

public class NodeInliningHelper {
    public static <F extends IExpressionNode, T extends IExpressionNode> T tryInline(
            T node, F subNode, Function<F, T> changer, Function<F, T> inlinedChanger) {
        IExpressionNode optimized = OptimizingInliningHelper.tryOptimizedInline(node);
        if (optimized != null) {
            return (T) optimized;
        }

        ExpressionDebugManager.debugStart("Inlining " + node);

        IExpressionNode inlined = subNode.inline();
        if (inlined instanceof IConstantNode) {
            T result = inlinedChanger.apply((F) inlined);
            ExpressionDebugManager.debugEnd("Fully inlined to " + result);
            return result;
        }

        if (inlined == subNode) {
            ExpressionDebugManager.debugEnd("Unable to inline at all!");
            return node;
        }

        T result = changer.apply((F) inlined);
        ExpressionDebugManager.debugEnd("Partially inlined to " + result);
        return result;
    }

    public static <L extends IExpressionNode, R extends IExpressionNode, T extends IExpressionNode> T tryInline(
            T node, L subNodeLeft, R subNodeRight,
            BiFunction<L, R, T> changer, BiFunction<L, R, T> inlinedChanger) {
        IExpressionNode optimized = OptimizingInliningHelper.tryOptimizedInline(node);
        if (optimized != null) {
            return (T) optimized;
        }

        ExpressionDebugManager.debugStart("Inlining " + node);

        IExpressionNode inlinedLeft = subNodeLeft.inline();
        IExpressionNode inlinedRight = subNodeRight.inline();
        if (inlinedLeft instanceof IConstantNode && inlinedRight instanceof IConstantNode) {
            T result = inlinedChanger.apply((L) inlinedLeft, (R) inlinedRight);
            ExpressionDebugManager.debugEnd("Fully inlined to " + result);
            return result;
        }

        if (inlinedLeft == subNodeLeft && inlinedRight == subNodeRight) {
            ExpressionDebugManager.debugEnd("Unable to inline at all!");
            return node;
        }

        T result = changer.apply((L) inlinedLeft, (R) inlinedRight);
        ExpressionDebugManager.debugEnd("Partially inlined to " + result);
        return result;
    }

    public static <A extends IExpressionNode, B extends IExpressionNode, C extends IExpressionNode, R extends IExpressionNode> R tryInline(
            R node, A nodeA, B nodeB, C nodeC,
            TriFunction<A, B, C, R> changer, TriFunction<A, B, C, R> inlinedChanger) {
        IExpressionNode optimized = OptimizingInliningHelper.tryOptimizedInline(node);
        if (optimized != null) {
            return (R) optimized;
        }

        ExpressionDebugManager.debugStart("Inlining " + node);

        IExpressionNode inlinedA = nodeA.inline();
        IExpressionNode inlinedB = nodeB.inline();
        IExpressionNode inlinedC = nodeC.inline();
        if (inlinedA instanceof IConstantNode
                && inlinedB instanceof IConstantNode
                && inlinedC instanceof IConstantNode) {
            R result = inlinedChanger.apply((A) inlinedA, (B) inlinedB, (C) inlinedC);
            ExpressionDebugManager.debugEnd("Fully inlined to " + result);
            return result;
        }

        if (inlinedA == nodeA && inlinedB == nodeB && inlinedC == nodeC) {
            ExpressionDebugManager.debugEnd("Unable to inline at all!");
            return node;
        }

        R result = changer.apply((A) inlinedA, (B) inlinedB, (C) inlinedC);
        ExpressionDebugManager.debugEnd("Partially inlined to " + result);
        return result;
    }

    public static <A extends IExpressionNode, B extends IExpressionNode, C extends IExpressionNode,
            D extends IExpressionNode, R extends IExpressionNode> R tryInline(
            R node, A nodeA, B nodeB, C nodeC, D nodeD,
            QuadFunction<A, B, C, D, R> changer, QuadFunction<A, B, C, D, R> inlinedChanger) {
        IExpressionNode optimized = OptimizingInliningHelper.tryOptimizedInline(node);
        if (optimized != null) {
            return (R) optimized;
        }

        ExpressionDebugManager.debugStart("Inlining " + node);

        IExpressionNode inlinedA = nodeA.inline();
        IExpressionNode inlinedB = nodeB.inline();
        IExpressionNode inlinedC = nodeC.inline();
        IExpressionNode inlinedD = nodeD.inline();
        if (inlinedA instanceof IConstantNode
                && inlinedB instanceof IConstantNode
                && inlinedC instanceof IConstantNode
                && inlinedD instanceof IConstantNode) {
            R result = inlinedChanger.apply(
                    (A) inlinedA, (B) inlinedB, (C) inlinedC, (D) inlinedD);
            ExpressionDebugManager.debugEnd("Fully inlined to " + result);
            return result;
        }

        if (inlinedA == nodeA && inlinedB == nodeB && inlinedC == nodeC && inlinedD == nodeD) {
            ExpressionDebugManager.debugEnd("Unable to inline at all!");
            return node;
        }

        R result = changer.apply(
                (A) inlinedA, (B) inlinedB, (C) inlinedC, (D) inlinedD);
        ExpressionDebugManager.debugEnd("Partially inlined to " + result);
        return result;
    }

    public static <A extends IExpressionNode, B extends IExpressionNode, C extends IExpressionNode,
            D extends IExpressionNode, E extends IExpressionNode, R extends IExpressionNode> R tryInline(
            R node, A nodeA, B nodeB, C nodeC, D nodeD, E nodeE,
            PentaFunction<A, B, C, D, E, R> changer,
            PentaFunction<A, B, C, D, E, R> inlinedChanger) {
        IExpressionNode optimized = OptimizingInliningHelper.tryOptimizedInline(node);
        if (optimized != null) {
            return (R) optimized;
        }

        ExpressionDebugManager.debugStart("Inlining " + node);

        IExpressionNode inlinedA = nodeA.inline();
        IExpressionNode inlinedB = nodeB.inline();
        IExpressionNode inlinedC = nodeC.inline();
        IExpressionNode inlinedD = nodeD.inline();
        IExpressionNode inlinedE = nodeE.inline();
        if (inlinedA instanceof IConstantNode
                && inlinedB instanceof IConstantNode
                && inlinedC instanceof IConstantNode
                && inlinedD instanceof IConstantNode
                && inlinedE instanceof IConstantNode) {
            R result = inlinedChanger.apply(
                    (A) inlinedA, (B) inlinedB, (C) inlinedC, (D) inlinedD, (E) inlinedE);
            ExpressionDebugManager.debugEnd("Fully inlined to " + result);
            return result;
        }

        if (inlinedA == nodeA && inlinedB == nodeB && inlinedC == nodeC
                && inlinedD == nodeD && inlinedE == nodeE) {
            ExpressionDebugManager.debugEnd("Unable to inline at all!");
            return node;
        }

        R result = changer.apply(
                (A) inlinedA, (B) inlinedB, (C) inlinedC, (D) inlinedD, (E) inlinedE);
        ExpressionDebugManager.debugEnd("Partially inlined to " + result);
        return result;
    }

    public interface PentaFunction<A, B, C, D, E, R> {
        R apply(A a, B b, C c, D d, E e);
    }

    public interface QuadFunction<A, B, C, D, R> {
        R apply(A a, B b, C c, D d);
    }

    public interface TriFunction<A, B, C, R> {
        R apply(A a, B b, C c);
    }
}

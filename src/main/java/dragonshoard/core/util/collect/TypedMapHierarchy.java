package dragonshoard.core.util.collect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.annotation.Nullable;

public class TypedMapHierarchy<V> implements TypedMap<V> {

    private final Map<Class<?>, Node<?>> nodes = new HashMap<>();

    @Override
    public <T extends V> T get(Class<T> clazz) {
        Node<?> node = nodes.get(clazz);
        if (node == null) {
            return null;
        }

        return clazz.cast(node.getFirstValue());
    }

    @Override
    public void put(V value) {
        Class<?> clazz = value.getClass();
        Node<?> node = nodes.get(clazz);

        if (node == null) {
            node = putNode(clazz);
        }

        node.setValue(value);
    }

    @Nullable
    private Node<?> getNode(Class<?> clazz) {
        return nodes.get(clazz);
    }

    private <T> Node<T> putNode(Class<T> clazz) {
        Node<T> node = new Node<>(clazz);
        nodes.put(clazz, node);

        for (Class<?> parentClass : getAllDirectParents(clazz)) {
            Node<?> parentNode = nodes.get(parentClass);

            if (parentNode == null) {
                parentNode = putNode(parentClass);
            }

            parentNode.children.add(node);
            node.parents.add(parentNode);
        }

        return node;
    }

    private static <T> List<Class<?>> getAllDirectParents(Class<T> clazz) {
        List<Class<?>> parents = new ArrayList<>();

        Class<? super T> superclass = clazz.getSuperclass();
        if (superclass != null) {
            parents.add(superclass);
        }

        Collections.addAll(parents, clazz.getInterfaces());
        return parents;
    }

    @Override
    public void clear() {
        nodes.clear();
    }

    @Override
    public void remove(V value) {
        Class<?> clazz = value.getClass();
        Node<?> node = getNode(clazz);

        if (node == null || !Objects.equals(value, node.value)) {
            return;
        }

        node.value = null;
        removeNode(node);
    }

    private <T> void removeNode(Node<T> node) {
        if (node.children.isEmpty()) {
            nodes.remove(node.clazz);

            for (Node<?> parent : node.parents) {
                parent.children.remove(node);
                removeNode(parent);
            }
        }
    }

    static class Node<T> {

        final Class<T> clazz;
        final List<Node<?>> parents = new ArrayList<>();
        final List<Node<?>> children = new ArrayList<>();

        T value;

        Node(Class<T> clazz) {
            this.clazz = clazz;
        }

        void setValue(Object newValue) {
            value = clazz.cast(newValue);
        }

        T getFirstValue() {
            if (value != null) {
                return value;
            }

            for (Node<?> child : children) {
                Object childValue = child.getFirstValue();

                if (childValue != null) {
                    return clazz.cast(childValue);
                }
            }

            return null;
        }
    }
}
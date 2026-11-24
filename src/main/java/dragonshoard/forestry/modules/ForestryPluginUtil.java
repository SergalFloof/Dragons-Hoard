
package dragonshoard.forestry.modules;

import java.lang.reflect.Constructor;
import java.lang.annotation.ElementType;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.ModFileScanData;
import org.objectweb.asm.Type;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.modules.IForestryModule;
import dragonshoard.forestry.core.utils.Log;

public final class ForestryPluginUtil {

    private ForestryPluginUtil() {
    }

    public static Map<String, List<IForestryModule>> getForestryModules() {
        List<IForestryModule> instances =
                getInstances(ForestryModule.class, IForestryModule.class);

        Map<String, List<IForestryModule>> modules = new LinkedHashMap<>();

        for (IForestryModule module : instances) {
            ForestryModule info =
                    module.getClass().getAnnotation(ForestryModule.class);

            if (info != null) {
                modules.computeIfAbsent(
                        info.containerID(),
                        key -> new ArrayList<>()
                ).add(module);
            }
        }

        return modules;
    }

    public static String getComment(IForestryModule module) {
        ForestryModule info =
                module.getClass().getAnnotation(ForestryModule.class);

        String descriptionKey = info.unlocalizedDescription();

        String comment = descriptionKey.isBlank()
                ? info.name()
                : Component.translatable(descriptionKey).getString();

        if (comment.isBlank()) {
            comment = info.name();
        }

        Set<ResourceLocation> dependencies = module.getDependencyUids();

        if (!dependencies.isEmpty()) {
            Iterator<ResourceLocation> iterator = dependencies.iterator();

            StringBuilder builder = new StringBuilder(comment);
            builder.append("\nDependencies: [ ").append(iterator.next());

            while (iterator.hasNext()) {
                builder.append(", ").append(iterator.next());
            }

            builder.append(" ]");
            comment = builder.toString();
        }

        return comment;
    }

    private static <T> List<T> getInstances(
            Class<?> annotationClass,
            Class<T> instanceClass
    ) {
        Type annotationType = Type.getType(annotationClass);
        Set<String> classNames = new LinkedHashSet<>();

        for (ModFileScanData scanData : ModList.get().getAllScanData()) {
            for (ModFileScanData.AnnotationData annotation
                    : scanData.getAnnotations()) {

                if (Objects.equals(annotation.annotationType(), annotationType)
                        && annotation.targetType() == ElementType.TYPE) {
                    classNames.add(annotation.clazz().getClassName());
                }
            }
        }

        List<T> instances = new ArrayList<>();

        for (String className : classNames) {
            try {
                Class<?> candidate = Class.forName(className);
                Class<? extends T> moduleClass =
                        candidate.asSubclass(instanceClass);

                Constructor<? extends T> constructor =
                        moduleClass.getDeclaredConstructor();

                constructor.setAccessible(true);
                instances.add(constructor.newInstance());

            } catch (
                    ReflectiveOperationException
                    | RuntimeException
                    | LinkageError exception
            ) {
                Log.error(
                        "Failed to load module class: {}",
                        className,
                        exception
                );
            }
        }

        return instances;
    }
}

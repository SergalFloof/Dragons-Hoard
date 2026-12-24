
package dragonshoard.core.util;

import dragonshoard.api.core.BCLog;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import net.minecraft.util.profiling.ProfilerFiller;

public class ProfilerUtil {

    public static void printProfilerResults(ProfilerFiller profiler, String rootName) {
        printProfilerResults(profiler, rootName, -1L);
    }

    public static void printProfilerResults(ProfilerFiller profiler, String rootName, long totalNanoseconds) {
        writeProfilerResults(profiler, rootName, totalNanoseconds, System.out::println);
    }

    public static void logProfilerResults(ProfilerFiller profiler, String rootName) {
        logProfilerResults(profiler, rootName, -1L);
    }

    public static void logProfilerResults(ProfilerFiller profiler, String rootName, long totalNanoseconds) {
        writeProfilerResults(profiler, rootName, totalNanoseconds, BCLog.logger::info);
    }

    public static void saveProfilerResults(ProfilerFiller profiler, String rootName, Path dest) throws IOException {
        saveProfilerResults(profiler, rootName, -1L, dest);
    }

    public static void saveProfilerResults(ProfilerFiller profiler, String rootName, File dest) throws IOException {
        dest = dest.getAbsoluteFile();
        dest.getParentFile().mkdirs();
        saveProfilerResults(profiler, rootName, -1L, dest.toPath());
    }

    public static void saveProfilerResults(ProfilerFiller profiler, String rootName, long totalNanoseconds,
            Path dest) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                dest,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.CREATE)) {
            writeProfilerResults(profiler, rootName, line -> {
                writer.write(line);
                writer.newLine();
            });
            writer.flush();
        }
    }

    public static <E extends Throwable> void writeProfilerResults(
            ProfilerFiller profiler, String rootName, ILogAcceptor<E> dest) throws E {
        writeProfilerResults(profiler, rootName, -1L, dest);
    }

    public static <E extends Throwable> void writeProfilerResults(
            ProfilerFiller profiler, String rootName, long totalNanoseconds, ILogAcceptor<E> dest) throws E {
        throw new UnsupportedOperationException(
                "Profiler result-tree access is not available through ProfilerFiller.");
    }

    public interface ILogAcceptor<E extends Throwable> {
        void write(String line) throws E;
    }

    public interface ProfilerEntry {
        void startSection(String name);

        void endSection();

        default void endStartSection(String name) {
            endSection();
            startSection(name);
        }
    }

    public static ProfilerEntry createEntry(ProfilerFiller p1, ProfilerFiller p2) {
        return new ProfilerEntry1(p1, p2);
    }

    private static final class ProfilerEntry1 implements ProfilerEntry {
        private final ProfilerFiller p1;
        private final ProfilerFiller p2;

        private ProfilerEntry1(ProfilerFiller p1, ProfilerFiller p2) {
            this.p1 = p1;
            this.p2 = p2;
        }

        @Override
        public void startSection(String name) {
            p1.push(name);
            p2.push(name);
        }

        @Override
        public void endSection() {
            p1.pop();
            p2.pop();
        }
    }
}

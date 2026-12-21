package de.informaticum.xjc.testing;

import static java.nio.charset.StandardCharsets.UTF_8;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.tools.ToolProvider;

/**
 * Classes compiled at test time into a temporary directory, so that they are known by {@linkplain #classLoader() their own class loader} only, but not by the class loader of
 * the tests and the plug-ins.
 */
public final class IsolatedClasses
implements AutoCloseable {

    private final URLClassLoader classLoader;

    private IsolatedClasses(final Path classDir)
    throws IOException {
        this.classLoader = new URLClassLoader(new URL[] { classDir.toUri().toURL() }, IsolatedClasses.class.getClassLoader());
    }

    /**
     * @param sources
     *            the Java sources to compile, mapped by their path relative to the source root (e.g., {@code "isolated/HasLabel.java"})
     * @return the compiled classes
     */
    public static IsolatedClasses compile(final Map<String, String> sources) {
        try {
            final var sourceDir = Files.createTempDirectory("isolated-sources");
            final var classDir = Files.createTempDirectory("isolated-classes");
            final List<String> arguments = new ArrayList<>(List.of("-d", classDir.toString()));
            for (final var source : sources.entrySet()) {
                final var file = sourceDir.resolve(source.getKey());
                Files.createDirectories(file.getParent());
                Files.writeString(file, source.getValue(), UTF_8);
                arguments.add(file.toString());
            }
            final var status = ToolProvider.getSystemJavaCompiler().run(null, null, null, arguments.toArray(String[]::new));
            if (status != 0) {
                throw new IllegalStateException("The isolated sources cannot be compiled: " + sources.keySet());
            }
            return new IsolatedClasses(classDir);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * @return the class loader that knows the compiled classes
     */
    public ClassLoader classLoader() {
        return this.classLoader;
    }

    /**
     * Runs the given action with {@linkplain #classLoader() the class loader of the compiled classes} as {@linkplain Thread#getContextClassLoader() context class loader}
     * of the current thread, and restores the former context class loader afterwards.
     *
     * @param <T>
     *            the result type
     * @param action
     *            the action to run
     * @return the result of the action
     */
    public <T> T asContextClassLoader(final Supplier<T> action) {
        final var thread = Thread.currentThread();
        final var former = thread.getContextClassLoader();
        thread.setContextClassLoader(this.classLoader);
        try {
            return action.get();
        } finally {
            thread.setContextClassLoader(former);
        }
    }

    @Override
    public void close()
    throws IOException {
        this.classLoader.close();
    }

}

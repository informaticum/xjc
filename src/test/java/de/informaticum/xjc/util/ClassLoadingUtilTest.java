package de.informaticum.xjc.util;

import static de.informaticum.xjc.util.ClassLoadingUtil.loadClass;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Map;
import org.junit.Test;
import de.informaticum.xjc.testing.IsolatedClasses;

public class ClassLoadingUtilTest {

    private static final String ISOLATED = "isolated.Initialising";

    private static IsolatedClasses isolated() {
        return IsolatedClasses.compile(Map.of("isolated/Initialising.java", "package isolated;\n"
                                                                            + "public class Initialising {\n"
                                                                            + "    static { if (true) throw new IllegalStateException(\"initialised\"); }\n"
                                                                            + "}\n"));
    }

    @Test
    public void loadsByBinaryName() {
        assertThat(loadClass("java.lang.String")).contains(String.class);
        assertThat(loadClass("java.lang.Thread$State")).contains(Thread.State.class);
        assertThat(loadClass(ClassLoadingUtilTest.class.getName())).contains(ClassLoadingUtilTest.class);
    }

    @Test
    public void loadsNothingForUnknownOrNullNames() {
        assertThat(loadClass("no.such.Clazz")).isEmpty();
        assertThat(loadClass("java.lang.Thread.State")).isEmpty();
        assertThat(loadClass(null)).isEmpty();
    }

    @Test
    public void loadsViaContextClassLoaderWithoutInitialising()
    throws Exception {
        try (final var isolated = isolated()) {
            assertThat(loadClass(ISOLATED)).isEmpty();
            final var loaded = isolated.asContextClassLoader(() -> loadClass(ISOLATED));
            assertThat(loaded).hasValueSatisfying(clazz -> assertThat(clazz.getClassLoader()).isSameAs(isolated.classLoader()));
        }
    }

    @Test
    public void loadsViaOwnClassLoaderWithoutContextClassLoader() {
        final var thread = Thread.currentThread();
        final var former = thread.getContextClassLoader();
        thread.setContextClassLoader(null);
        try {
            assertThat(loadClass(ClassLoadingUtilTest.class.getName())).contains(ClassLoadingUtilTest.class);
        } finally {
            thread.setContextClassLoader(former);
        }
    }

}

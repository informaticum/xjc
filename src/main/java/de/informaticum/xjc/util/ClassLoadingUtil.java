package de.informaticum.xjc.util;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Util class (technically a non-instantiable enum container) to load classes by name the very same way throughout the plug-ins.
 */
public enum ClassLoadingUtil {
    ;

    /**
     * Loads the class of the given binary name (e.g., {@code java.lang.Thread$State}) without initialising it. The class loaders are asked in this order: first the
     * {@linkplain Thread#getContextClassLoader() context class loader} of the current thread (if any), then the class loader of the plug-ins.
     *
     * @implNote The context class loader comes first, just as with {@link com.sun.codemodel.JCodeModel#ref(String)}: build tools running XJC (e.g., Maven plug-ins) usually
     *           set it to a class loader that knows the dependencies of the project, whereas the class loader of the plug-ins only knows the plug-ins and their own
     *           dependencies.
     * @param binaryName
     *            the binary name of the class to load
     * @return the loaded class, or nothing if no class loader knows it (in particular if {@code binaryName} is {@code null})
     */
    public static final Optional<Class<?>> loadClass(final String binaryName) {
        if (binaryName == null) {
            return Optional.empty();
        }
        final var loaders = new ArrayList<ClassLoader>();
        final var context = Thread.currentThread().getContextClassLoader();
        if (context != null) {
            loaders.add(context);
        }
        loaders.add(ClassLoadingUtil.class.getClassLoader());
        for (final var loader : loaders) {
            try {
                return Optional.of(Class.forName(binaryName, false, loader));
            } catch (final ClassNotFoundException | LinkageError notLoadable) {
                continue;
            }
        }
        return Optional.empty();
    }

}

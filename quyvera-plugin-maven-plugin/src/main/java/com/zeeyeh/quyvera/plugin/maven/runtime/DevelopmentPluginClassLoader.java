package com.zeeyeh.quyvera.plugin.maven.runtime;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * @author Qinloren
 * @date 2026/11/18 11:27
 */
public final class DevelopmentPluginClassLoader extends URLClassLoader {

    private static final String SDK_PACKAGE =
            "com.zeeyeh.quyvera.plugin.sdk.";

    private static final String[] PARENT_FIRST_PACKAGES = {
            "java.",
            "javax.",
            "jdk.",
            "sun.",
            "org.slf4j.",
            SDK_PACKAGE
    };

    public DevelopmentPluginClassLoader(
            URL[] urls,
            ClassLoader parent
    ) {
        super(urls, parent);
    }

    @Override
    protected Class<?> loadClass(
            String name,
            boolean resolve
    ) throws ClassNotFoundException {

        synchronized (getClassLoadingLock(name)) {

            Class<?> loaded = findLoadedClass(name);

            if (loaded != null) {
                if (resolve) {
                    resolveClass(loaded);
                }
                return loaded;
            }

            if (isParentFirst(name)) {
                return super.loadClass(name, resolve);
            }

            try {
                Class<?> type = findClass(name);

                if (resolve) {
                    resolveClass(type);
                }

                return type;

            } catch (ClassNotFoundException ignored) {
                return super.loadClass(name, resolve);
            }
        }
    }

    private boolean isParentFirst(String className) {
        for (String prefix : PARENT_FIRST_PACKAGES) {
            if (className.startsWith(prefix)) {
                return true;
            }
        }

        return false;
    }
}
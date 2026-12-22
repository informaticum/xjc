package de.informaticum.xjc.api;

import static java.util.ResourceBundle.getBundle;
import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Convenient declaration of a locale-specific message ({@link String}-based), intended to be adopted in {@code enum} scenarios. Using this interface, the {@linkplain Enum#name()
 * enum constant name} will be used as the resource bundle lookup key when returning a formatted message (either {@linkplain #format(Object...) with parameters} or
 * {@linkplain #text() without}). Further, the format pattern must follow the {@link MessageFormat} conventions.
 */
public abstract interface ResourceBundleEntry {

    /**
     * Refers to {@link ResourceBundle#getBundle(String)} using the name of the given class with package name replacement (i.e., replaces package infix {@code .i18n.} by
     * {@code .l10n.}).
     *
     * @param baseClass
     *            the base name of the resource bundle, a fully qualified class name
     * @exception NullPointerException
     *                see {@link ResourceBundle#getBundle(String)}
     * @exception MissingResourceException
     *                see {@link ResourceBundle#getBundle(String)}
     * @return a resource bundle for the given base name and the default locale
     */
    public static ResourceBundle defaultLocalisedBundleFor(final Class<? extends ResourceBundleEntry> baseClass)
    throws NullPointerException, MissingResourceException {
        return getBundle(baseClass.getName().replace(".i18n.", ".l10n."));
    }

    /**
     * The name of this single entry, used when returning a formatted message (either {@linkplain #format(Object...) with parameters} or {@linkplain #text() without}). This method
     * name is intentionally similar to {@link Enum#name()}.
     *
     * @return name of this single entry
     */
    public abstract String name();

    /**
     * Returns the resource bundle that contains this entry.
     *
     * @return resource bundle to query this entry from
     */
    public abstract ResourceBundle bundle();

    /**
     * Returns the message of this resource bundle entry, formatted with the given arguments.
     *
     * @implNote Before the message is formatted, the current implementation compresses all space-sequences within the original resource bundle entry's {@link String} value (i.e.,
     *           replaces all {@code "\u0020+"} with {@code "\u0020"}).
     * @param arguments
     *            all arguments to be used for {@link MessageFormat#format(String, Object...)}.
     * @return the formatted message, based on this resource bundle entry's string value and formatted according to the conventions of {@link MessageFormat}
     */
    public default String format(final Object... arguments) {
        final var pattern = this.bundle().getString(this.name()).replaceAll(" +", " ");
        return MessageFormat.format(pattern, arguments);
    }

    /**
     * Returns the message of this resource bundle entry, formatted without any argument.
     *
     * @implNote The current implementation refers to {@link #format(Object...)} without specifying an argument.
     * @return the formatted message, based on this resource bundle entry's string value and formatted according to the conventions of {@link MessageFormat}
     */
    public default String text() {
        return this.format();
    }

}

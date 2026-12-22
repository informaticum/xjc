package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.CHANGES_BEGIN;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.CHANGES_END;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.CHANGES_OF_CATEGORY;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.GENERATED_CLASS_NOTE;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.REFACTORED_CLASS_NOTE;
import static de.informaticum.xjc.util.CodeRetrofit.javadocSection;
import static java.lang.String.format;
import static java.util.Collections.synchronizedMap;
import java.util.EnumMap;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.WeakHashMap;
import com.sun.codemodel.JDefinedClass;
import de.informaticum.xjc.api.ResourceBundleEntry;
import de.informaticum.xjc.plugins.i18n.ClassNotesMessages;

/**
 * The changes of all plug-ins, collected per class, and described by one single paragraph within the Javadoc of that class (instead of one note at each affected element). This
 * is intentionally not an {@code @implNote}: The {@code javadoc} tool rejects that tag as unknown unless the user declares it.
 *
 * The note is rendered anew with each change and replaces the previous one. Thus, it is complete after the last plug-in, although no plug-in knows whether it is the last one. The
 * text does not depend on the order of the plug-ins, since the changes are sorted by their category and by their message.
 *
 * @implNote The key is the class object itself and not its full name, since the very same class may be generated several times within one JVM (e.g., by several WSDL files with a
 *           common schema), and those runs must not affect each other. The keys are weak and the values solely consist of text (i.e., they do not refer to the code model), so
 *           the garbage collector is able to dispose each finished XJC run.
 */
/*package*/ final class ClassNotes {

    private static final Map<JDefinedClass, ClassNotes> NOTES = synchronizedMap(new WeakHashMap<>());

    private static final String CHANGE_SEPARATOR = "; ";

    private static final String LINE_BREAK = format("%n");

    /**
     * The changes of each category, sorted by their message key (see {@link #sortKeyOf(ResourceBundleEntry, String)}).
     */
    private final Map<ClassNotesMessages, SortedMap<String, String>> changes = new EnumMap<>(ClassNotesMessages.class);

    private ResourceBundleEntry introduction = REFACTORED_CLASS_NOTE;

    /**
     * The text as it is currently part of the Javadoc; {@code null} if there is none yet.
     */
    private String rendered = null;

    private ClassNotes() {
    }

    /**
     * Notes a change of the given class. (A change that has already been noted does not appear twice.)
     *
     * @param $Class
     *            the changed class
     * @param category
     *            the category of the change
     * @param change
     *            the message that describes the change
     * @param arguments
     *            the arguments of the message
     */
    /*package*/ static final void note(final JDefinedClass $Class, final ClassNotesMessages category, final ResourceBundleEntry change, final Object... arguments) {
        final var text = change.format(arguments);
        final var notes = NOTES.computeIfAbsent($Class, any -> new ClassNotes());
        notes.changes.computeIfAbsent(category, any -> new TreeMap<>()).put(sortKeyOf(change, text), text);
        notes.updateJavadoc($Class);
    }

    /**
     * Notes that a plug-in did not only change but generate the given class.
     *
     * @param $Class
     *            the generated class
     */
    /*package*/ static final void noteGenerated(final JDefinedClass $Class) {
        final var notes = NOTES.computeIfAbsent($Class, any -> new ClassNotes());
        notes.introduction = GENERATED_CLASS_NOTE;
        notes.updateJavadoc($Class);
    }

    /**
     * Sorts the changes in the order of declaration of their messages (i.e., neither alphabetically nor in the order of the plug-ins).
     */
    private static final String sortKeyOf(final ResourceBundleEntry change, final String text) {
        final var ordinal = change instanceof Enum ? ((Enum<?>) change).ordinal() : Integer.MAX_VALUE;
        return format("%s#%010d#%s", change.getClass().getName(), ordinal, text);
    }

    private final void updateJavadoc(final JDefinedClass $Class) {
        final var text = this.render();
        final var $javadoc = $Class.javadoc();
        final var index = this.rendered == null ? -1 : $javadoc.indexOf(this.rendered);
        if (index < 0) {
            javadocSection($javadoc).append(text);
        } else {
            $javadoc.set(index, text);
        }
        this.rendered = text;
    }

    private final String render() {
        final var text = new StringBuilder(this.introduction.text());
        if (this.changes.isEmpty()) {
            return text.append(".").toString();
        }
        text.append(CHANGES_BEGIN.text());
        this.changes.forEach((category, texts) -> text.append(LINE_BREAK).append(CHANGES_OF_CATEGORY.format(category.text(), String.join(CHANGE_SEPARATOR, texts.values()))));
        return text.append(LINE_BREAK).append(CHANGES_END.text()).toString();
    }

}

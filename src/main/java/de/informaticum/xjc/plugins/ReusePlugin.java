package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.plugins.ClassNotes.note;
import static de.informaticum.xjc.plugins.i18n.ClassNotesMessages.CONSTANTS;
import static de.informaticum.xjc.plugins.i18n.ReusePluginMessages.OPTION_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.ReusePluginMessages.PUBLIC_QNAMES_COMMENT;
import static de.informaticum.xjc.plugins.i18n.ReusePluginMessages.PUBLIC_QNAMES_NOTE;
import static de.informaticum.xjc.plugins.i18n.ReusePluginMessages.REUSE_QNAMES_DESCRIPTION;
import static java.util.Arrays.asList;
import static org.slf4j.LoggerFactory.getLogger;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.List;
import java.util.Map.Entry;
import java.util.OptionalInt;
import javax.xml.namespace.QName;
import com.sun.codemodel.JDefinedClass;
import com.sun.tools.xjc.outline.ElementOutline;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;
import org.slf4j.Logger;

/**
 * Specific {@linkplain com.sun.tools.xjc.Plugin XJC plug-in} to widen the usage of the generated elements, i.e., to modify the accessibility of the {@code QName} constants to
 * {@code public}.
 */
public final class ReusePlugin
extends AdoptAnnotationsPlugin {

    private static final Logger LOG = getLogger(ReusePlugin.class);
    private static final String PUBLIC_QNAME = "Modify accessibility of QName [{}#{}] to [public].";

    private static final String OPTION_NAME = "informaticum-xjc-reuse";
    private final CommandLineArgument optionReuseQNames = new CommandLineArgument("reuse-qnames", REUSE_QNAMES_DESCRIPTION.text());

    /**
     * Creates a new instance of this XJC plug-in.
     */
    public ReusePlugin() {
    }

    @Override
    public final Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>(OPTION_NAME, OPTION_DESCRIPTION.text());
    }

    /**
     * @implNote Runs early, since its order is irrelevant (it only modifies the accessibility of the constants of the object factories and the element classes).
     */
    @Override
    protected final OptionalInt getExecutionPosition() {
        return OptionalInt.of(200);
    }

    @Override
    public final List<XjcOption> getPluginArguments() {
        return asList(this.optionReuseQNames);
    }

    @Override
    protected final boolean runObjectFactory(final JDefinedClass $Factory) {
        this.optionReuseQNames.doOnActivation(this::setQNamesPublic, $Factory, true);
        return true;
    }

    /**
     * @implNote With the global binding customisation {@code generateElementClass="true"}, XJC moves the {@link QName} of each global element from the object factory into the
     *           class of that element. Since XJC's plug-in {@code mark-generated} does not annotate these classes, there is no annotation to extend.
     */
    @Override
    protected final boolean runElement(final ElementOutline element) {
        this.optionReuseQNames.doOnActivation(this::setQNamesPublic, element.implClass, false);
        return true;
    }

    private final void setQNamesPublic(final JDefinedClass $Class, final boolean isAnnotated) {
        final var $QName = this.reference(QName.class);
        final var $fields = $Class.fields().values();
        final var $qNameFields = $fields.stream().filter($f -> $QName.isAssignableFrom($f.type().boxify()));
        $qNameFields.forEach($q -> {
            LOG.info(PUBLIC_QNAME, $Class.fullName(), $q.name());
            if (isAnnotated) {
                this.appendGeneratedAnnotation($Class, $q, PUBLIC_QNAMES_COMMENT.format(ReusePlugin.class.getName()));
            }
            note($Class, CONSTANTS, PUBLIC_QNAMES_NOTE);
            $q.mods().setPublic();
        });
    }

}

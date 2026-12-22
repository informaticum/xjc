package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.plugins.i18n.TracePluginMessages.OPTION_DESCRIPTION;
import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static org.slf4j.LoggerFactory.getLogger;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Map.Entry;
import java.util.OptionalInt;
import com.sun.codemodel.JDefinedClass;
import com.sun.tools.xjc.model.CElementInfo;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.ElementOutline;
import com.sun.tools.xjc.outline.EnumOutline;
import com.sun.tools.xjc.outline.PackageOutline;
import de.informaticum.xjc.api.BasePlugin;
import org.slf4j.Logger;

/**
 * Specific {@linkplain com.sun.tools.xjc.Plugin XJC plug-in} to log a message (TRACE level) for each considered component, mainly intended to enable debugging purposes.
 */
public final class TracePlugin
extends BasePlugin {

    private static final Logger LOG = getLogger(TracePlugin.class);
    private static final String CURRENT_ENTITY = "Current {} is [{}].";

    private static final String OPTION_NAME = "informaticum-xjc-trace";

    /**
     * Creates a new instance of this XJC plug-in.
     */
    public TracePlugin() {
    }

    @Override
    public final Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>(OPTION_NAME, OPTION_DESCRIPTION.text());
    }

    /**
     * @implNote Runs first, since its order is irrelevant (it only logs the visited entities).
     */
    @Override
    protected final OptionalInt getExecutionPosition() {
        return OptionalInt.of(100);
    }

    @Override
    protected final boolean runPackage(final PackageOutline pakkage) {
        LOG.trace(CURRENT_ENTITY, "Package", fullNameOf(pakkage));
        return true;
    }

    @Override
    protected final boolean runObjectFactory(final JDefinedClass $Factory) {
        LOG.trace(CURRENT_ENTITY, "Object-Factory", $Factory.fullName());
        return true;
    }

    @Override
    protected final boolean runClass(final ClassOutline clazz) {
        LOG.trace(CURRENT_ENTITY, "Class", fullNameOf(clazz));
        return true;
    }

    @Override
    protected final boolean runEnum(final EnumOutline enumeration) {
        LOG.trace(CURRENT_ENTITY, "Enum", fullNameOf(enumeration));
        return true;
    }

    @Override
    protected final boolean runElement(final ElementOutline element) {
        LOG.trace(CURRENT_ENTITY, "Element (with its own class)", fullNameOf(element));
        return true;
    }

    @Override
    protected final boolean runElementInfo(final CElementInfo info) {
        LOG.trace(CURRENT_ENTITY, "Element (without its own class)", info.fullName());
        return true;
    }

}

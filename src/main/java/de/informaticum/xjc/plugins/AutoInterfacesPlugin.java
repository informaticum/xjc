package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.plugins.i18n.AutoInterfacesPluginMessages.NAMED_CANDIDATES_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.AutoInterfacesPluginMessages.OPTION_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.AutoInterfacesPluginMessages.UNKNOWN_CANDIDATE;
import static java.util.Arrays.asList;
import static org.slf4j.LoggerFactory.getLogger;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import com.sun.codemodel.JDefinedClass;
import com.sun.tools.xjc.outline.ClassOutline;
import de.informaticum.xjc.api.BasePlugin;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.InterfaceCandidate;
import de.informaticum.xjc.api.XjcOption;
import org.slf4j.Logger;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/**
 * Specific {@linkplain com.sun.tools.xjc.Plugin XJC plug-in} to add the given interfaces to those generated classes that comply with them.
 */
public final class AutoInterfacesPlugin
extends BasePlugin {

    private static final Logger LOG = getLogger(AutoInterfacesPlugin.class);
    private static final String ADD_INTERFACE = "Add interface [{}] to [{}] (because identified as compliant).";
    private static final String SKIP_INTERFACE = "Skip interface [{}] for [{}] (because identified as non-compliant).";

    private static final String OPTION_NAME = "informaticum-xjc-autointerfaces";
    private final CommandLineArgument optionNamedCandidates = new CommandLineArgument("autointerfaces-candidates", NAMED_CANDIDATES_DESCRIPTION.format("fqcns"), "fqcns");

    private final List<InterfaceCandidate> candidates = new ArrayList<>();

    /**
     * Creates a new instance of this XJC plug-in.
     */
    public AutoInterfacesPlugin() {
    }

    @Override
    public final Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>(OPTION_NAME, OPTION_DESCRIPTION.text());
    }

    @Override
    public final List<XjcOption> getPluginArguments() {
        return asList(this.optionNamedCandidates);
    }

    /**
     * Reads the interface candidates once per run. If there is none, the plug-in does nothing (this case is reported by the general warning on a plug-in activated
     * without any of its own options). Each interface candidate that is {@linkplain InterfaceCandidate#isKnownIn(com.sun.codemodel.JCodeModel) unknown} (e.g., a misspelt
     * name) is reported as a warning, since it is never added to any class.
     *
     * @implNote The former draft also considered interface candidates provided as Java services (see {@link java.util.ServiceLoader}). That approach has been removed,
     *           because it was never finished, and the option {@code -autointerfaces-candidates} covers the need.
     */
    @Override
    protected final boolean prepareRun()
    throws SAXException {
        this.candidates.clear();
        if (this.optionNamedCandidates.isActivated()) {
            for (final var fqcn : this.optionNamedCandidates.getParameterValues().get(0).split(",")) {
                this.candidates.add(InterfaceCandidate.of(fqcn.strip()));
            }
        }
        final var $model = this.outline().getCodeModel();
        for (final var candidate : this.candidates) {
            if (!candidate.isKnownIn($model)) {
                this.errorHandler().warning(new SAXParseException(UNKNOWN_CANDIDATE.format(candidate.name()), null));
            }
        }
        return true;
    }

    /**
     * @implNote There is no need to descend into the nested classes here: XJC provides a separate {@link ClassOutline} for each nested class anyway.
     */
    @Override
    protected final boolean runClass(final ClassOutline clazz) {
        this.attachApplicableInterfaces(clazz.getImplClass());
        return true;
    }

    private final void attachApplicableInterfaces(final JDefinedClass implClass) {
        for (final var candidate : this.candidates) {
            if (candidate.isCompliedBy(implClass)) {
                LOG.info(ADD_INTERFACE, candidate.name(), implClass.fullName());
                candidate.addInterfaceInto(implClass);
                // TODO: Add Javadoc/@Generated-comment
            } else {
                LOG.info(SKIP_INTERFACE, candidate.name(), implClass.fullName());
            }
        }
    }

}

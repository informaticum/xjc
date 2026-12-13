package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.plugins.i18n.AutoInterfacesPluginMessages.NAMED_CANDIDATES_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.AutoInterfacesPluginMessages.OPTION_DESCRIPTION;
import static java.util.Arrays.asList;
import static org.slf4j.LoggerFactory.getLogger;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.List;
import java.util.Map.Entry;
//import java.util.ServiceLoader;
import com.sun.codemodel.JDefinedClass;
import com.sun.tools.xjc.outline.ClassOutline;
import de.informaticum.xjc.api.BasePlugin;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.InterfaceCandidate;
import de.informaticum.xjc.api.InterfaceCandidatesService;
import de.informaticum.xjc.api.XjcOption;
import org.slf4j.Logger;

/**
 * Specific {@linkplain com.sun.tools.xjc.Plugin XJC plug-in} to add the given interfaces to those generated classes that comply with them.
 */
public final class AutoInterfacesPlugin
extends BasePlugin {

    private static final Logger LOG = getLogger(AutoInterfacesPlugin.class);
//    private static final String CURRENT_SERVICE = "Fetch interfaces from service [{}] to attach where applicable.";
    private static final String NO_SERVICE = "Even though this [{}] XJC plug-in has been activated, there has been no available service for [{}].";
    private static final String ADD_INTERFACE = "Add interface [{}] to [{}] (because identified as compliant).";
    private static final String SKIP_INTERFACE = "Skip interface [{}] for [{}] (because identified as non-compliant).";

    private static final String OPTION_NAME = "informaticum-xjc-autointerfaces";
    private final CommandLineArgument optionNamedCandidates = new CommandLineArgument("autointerfaces-candidates", NAMED_CANDIDATES_DESCRIPTION.format("fqcns"), "fqcns");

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

//    private static final ServiceLoader<InterfaceCandidatesService> BASE_TYPE_SOURCES = ServiceLoader.load(InterfaceCandidatesService.class);

    @Override
    protected final boolean runClass(final ClassOutline clazz) {
        this.runClass(clazz.getImplClass());
        return true;
    }

    private final void runClass(final JDefinedClass implClass) {
        this.attachApplicableInterfaces(implClass);
        implClass.classes().forEachRemaining(this::runClass);
    }

    private final void attachApplicableInterfaces(final JDefinedClass implClass) {
//        for (final var service : BASE_TYPE_SOURCES) {
//            LOG.info(CURRENT_SERVICE, service.getClass().getName());
//            for (final var candidate : service.getInterfaceCandidates()) {
//                if (candidate.isCompliedBy(implClass)) {
//                    LOG.info(ADD_INTERFACE, candidate.name(), implClass.fullName());
//                    candidate.addInterfaceInto(implClass);
//                    // TODO: Add Javadoc/@Generated-comment
//                } else {
//                    LOG.info(SKIP_INTERFACE, candidate.name(), implClass.fullName());
//                }
//            }
//        }
        if (this.optionNamedCandidates.isActivated()) {
            for (final var fqcn : this.optionNamedCandidates.getParameterValues().get(0).split(",")) {
                final var candidate = InterfaceCandidate.of(fqcn.strip());
                if (candidate.isCompliedBy(implClass)) {
                    LOG.info(ADD_INTERFACE, candidate.name(), implClass.fullName());
                    candidate.addInterfaceInto(implClass);
                    // TODO: Add Javadoc/@Generated-comment
                } else {
                    LOG.info(SKIP_INTERFACE, candidate.name(), implClass.fullName());
                }
            }
        } else {
            LOG.warn(NO_SERVICE, OPTION_NAME, InterfaceCandidatesService.class.getName());
        }
    }

}

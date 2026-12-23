package de.informaticum.xjc.plugins;

import static com.sun.codemodel.JExpr.direct;
import static com.sun.codemodel.JExpr.lit;
import static de.informaticum.xjc.plugins.i18n.AdoptAnnotationsPluginMessages.ADOPT_GENERATED_CLASS_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.AdoptAnnotationsPluginMessages.ADOPT_GENERATED_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.AdoptAnnotationsPluginMessages.ADOPT_GENERATED_NODATE_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.AdoptAnnotationsPluginMessages.MARK_GENERATED_TWICE;
import static de.informaticum.xjc.util.CodeModelAnalysis.render;
import static de.informaticum.xjc.util.CodeRetrofit.copyAnnotation;
import static java.time.ZonedDateTime.now;
import static java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME;
import static java.util.Arrays.asList;
import static java.util.Optional.ofNullable;
import static org.slf4j.LoggerFactory.getLogger;
import java.util.List;
import java.util.Optional;
import com.sun.codemodel.JAnnotatable;
import com.sun.codemodel.JAnnotationUse;
import com.sun.tools.xjc.AbortException;
import com.sun.tools.xjc.Plugin;
import com.sun.tools.xjc.model.Model;
import org.slf4j.Logger;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import de.informaticum.xjc.api.BasePlugin;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;

/**
 * Base class for custom {@linkplain Plugin XJC plug-ins} for the purpose of adopting the {@link javax.annotation.processing.Generated}-annotation behaviour of the
 * {@linkplain com.sun.tools.xjc.addon.at_generated.PluginImpl AtGenerated-Plugin}. In detail, it adopts the XJC options {@link #optionAdoptGenerated},
 * {@link #optionAdoptGeneratedNoDate}, and {@link #optionAdoptGeneratedClass}. Depending on whether they are activated or not, the code will similarly create such annotations (or
 * will copy and adopt these if already present).
 * 
 * @implNote This plug-in adopts the {@link javax.annotation.processing.Generated}-annotation behaviour of the
 *           {@linkplain com.sun.tools.xjc.addon.at_generated.PluginImpl AtGenerated-Plugin}. Thus, the arguments of this plug-in must be listed as
 *           {@linkplain #getCadgerArguments() cadger arguments}.
 */
public abstract class AdoptAnnotationsPlugin
extends BasePlugin {

    private static final Logger LOG = getLogger(AdoptAnnotationsPlugin.class);

    private static final String MARK_GENERATED_RUNS_LATER = "XJC's plug-in [-{}] runs after the informaticum's XJC plug-ins; thus, these plug-ins do not annotate their code. "
                                                          + "Provide the XJC argument '-mark-generated' before the arguments of these plug-ins in order to get their annotations.";

    /**
     * The fully-qualified name of the default {@code Generated} annotation. It equals the original default value of {@link com.sun.tools.xjc.addon.at_generated.PluginImpl}
     * within the XJC version this project is built against (i.e., {@code javax.annotation.Generated} with JAXB 2.3). Thus, the informaticum's plug-ins and XJC itself use the
     * same annotation unless {@code -Xann} specifies another one.
     *
     * @implNote This value is not read from {@link com.sun.tools.xjc.addon.at_generated.PluginImpl} at runtime, since that plug-in does not publish it. Instead, a test
     *           verifies that this value equals the annotation XJC itself generates. If an update of XJC changes its default, that test fails and this value must be adapted.
     */
    /*package*/ static final String DEFAULT_GENERATED_ANNOTATION = "javax.annotation.Generated";

    /**
     * The option name of XJC's own {@code Generated}-plug-in, i.e., {@link com.sun.tools.xjc.addon.at_generated.PluginImpl#getOptionName()}. (That plug-in is identified by its
     * option name, since its package is not exported by the module of XJC.)
     */
    private static final String MARK_GENERATED = "mark-generated";

    /**
     * The option name of the original {@code Generated}-plug-in: {@link com.sun.tools.xjc.addon.at_generated.PluginImpl#getOptionName()}.
     */
    protected final CommandLineArgument optionAdoptGenerated = new CommandLineArgument(MARK_GENERATED, ADOPT_GENERATED_DESCRIPTION.format(DEFAULT_GENERATED_ANNOTATION));

    /**
     * The additional argument of the original {@code Generated}-plug-in to decide whether or not to include a date field:
     * {@link com.sun.tools.xjc.addon.at_generated.PluginImpl#getUsage()}.
     */
    protected final CommandLineArgument optionAdoptGeneratedNoDate = new CommandLineArgument("noDate", ADOPT_GENERATED_NODATE_DESCRIPTION.text());

    /**
     * The additional argument of the original {@code Generated}-plug-in to specify an alternate {@code Generated} annotation class:
     * {@link com.sun.tools.xjc.addon.at_generated.PluginImpl#getUsage()}.
     */
    protected final CommandLineArgument optionAdoptGeneratedClass = new CommandLineArgument("Xann", ADOPT_GENERATED_CLASS_DESCRIPTION.format("annotation", DEFAULT_GENERATED_ANNOTATION), "annotation");

    /**
     * The model that has already been {@linkplain #postProcessModel(Model, ErrorHandler) handled} by this plug-in.
     */
    private Model handledModel = null;

    /**
     * If there is no template date, this singleton timestamp will be used.
     * 
     * @see com.sun.tools.xjc.addon.at_generated.PluginImpl#date
     * @see com.sun.tools.xjc.addon.at_generated.PluginImpl#getISO8601Date()
     */
    private static final String TIMESTAMP = now().withNano(0).format(ISO_OFFSET_DATE_TIME);

    /**
     * Creates a new instance of this XJC plug-in.
     */
    protected AdoptAnnotationsPlugin() {
    }

    @Override
    public List<XjcOption> getCadgerArguments() {
        return asList(this.optionAdoptGenerated, this.optionAdoptGeneratedNoDate, this.optionAdoptGeneratedClass);
    }

    /**
     * Reports problems concerning XJC's own {@code -mark-generated} plug-in (i.e., {@link com.sun.tools.xjc.addon.at_generated.PluginImpl}). Once per model, the first of the
     * informaticum's annotating plug-ins
     * <ul>
     * <li>warns if XJC's plug-in has been activated more than once (e.g., by Apache CXF's option {@code markGenerated} and by the XJC argument {@code -mark-generated}), since then
     * XJC annotates each element more than once, and</li>
     * <li>informs if XJC's plug-in runs after the informaticum's annotating plug-ins (e.g., if the XJC argument {@code -mark-generated} follows the arguments of these plug-ins,
     * or by Apache CXF's option {@code markGenerated}, which activates {@code -mark-generated} after all other XJC arguments), since then these plug-ins do not
     * {@linkplain #isMarkGeneratedRunningLater() annotate} the code at all.</li>
     * </ul>
     */
    @Override
    public void postProcessModel(final Model model, final ErrorHandler errorHandler) {
        super.postProcessModel(model, errorHandler);
        final var plugins = model.options.activePlugins;
        final var annotating = plugins.stream().filter(AdoptAnnotationsPlugin.class::isInstance).findFirst();
        if (annotating.orElse(null) == this && this.handledModel != model) {
            this.handledModel = model;
            final var activations = plugins.stream().map(Plugin::getOptionName).filter(MARK_GENERATED::equals).count();
            if (activations > 1) {
                try {
                    errorHandler.warning(new SAXParseException(MARK_GENERATED_TWICE.format(activations), null));
                } catch (final SAXException abort) {
                    throw new AbortException();
                }
            }
            if (isMarkGeneratedRunningLater(plugins)) {
                LOG.info(MARK_GENERATED_RUNS_LATER, MARK_GENERATED);
            }
        }
    }

    /**
     * Checks whether XJC's own {@code -mark-generated} plug-in runs after (any of) the informaticum's annotating plug-ins within the current XJC run.
     *
     * @return {@code true} iff XJC's own {@code -mark-generated} plug-in runs after the informaticum's annotating plug-ins
     * @see #isMarkGeneratedRunningLater(List)
     */
    protected final boolean isMarkGeneratedRunningLater() {
        return isMarkGeneratedRunningLater(this.options().activePlugins);
    }

    /**
     * Checks whether XJC's own {@code -mark-generated} plug-in runs after (any of) the informaticum's annotating plug-ins. In that case, the informaticum's plug-ins do not
     * annotate their code at all, since XJC's plug-in annotates the classes, their methods, and their fields afterwards (regardless of existing annotations) -- and that would
     * result in duplicate annotations. (XJC's plug-in is identified by its {@linkplain Plugin#getOptionName() option name}, since its package is not exported by the module of XJC.
     * The plug-in may run later due to the order of the XJC arguments or due to a late activation, e.g., by Apache CXF's option {@code markGenerated}.)
     *
     * @param plugins
     *            the activated plug-ins (in order of their execution)
     * @return {@code true} iff XJC's own {@code -mark-generated} plug-in runs after the first of the informaticum's annotating plug-ins
     */
    public static final boolean isMarkGeneratedRunningLater(final List<Plugin> plugins) {
        var annotating = false;
        for (final var plugin : plugins) {
            annotating |= plugin instanceof AdoptAnnotationsPlugin;
            if (annotating && MARK_GENERATED.equals(plugin.getOptionName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Appends a specific comment into the existing {@code Generated} annotation of a given target. If no such annotation exists, the annotation will be
     * {@linkplain de.informaticum.xjc.util.CodeRetrofit#copyAnnotation(com.sun.codemodel.JAnnotationUse, JAnnotatable) copied} from the given template component. If there is no
     * such template annotation, a new empty annotation will be attached.
     *
     * @implNote This method does not set/alter the {@code value} field of the {@code Generated} annotation. It neither sets/alters the {@code date} field.
     * @param $template
     *            the template component to copy the {@code Generated} annotation from (if necessary and if present)
     * @param $target
     *            the target of the {@code Generated} annotation
     * @param comment
     *            the comment to put into the {@code Generated} annotation
     * @return the annotation instance for further actions; the {@linkplain Optional#empty() empty Optional} if {@link #optionAdoptGenerated} is not activated or if XJC's
     *         own {@code -mark-generated} plug-in {@linkplain #isMarkGeneratedRunningLater() runs later}
     */
    protected final Optional<JAnnotationUse> appendGeneratedAnnotation(final JAnnotatable $template, final JAnnotatable $target, final String comment) {
        if (this.isMarkGeneratedRunningLater()) {
            return Optional.empty();
        }
        return this.optionAdoptGenerated.getOnActivation(() -> this.getOrCopyOrAttachAnnotation($template, $target, comment))
                              .map($a -> this.setDateIfMissing($a))
                              .map($a -> appendComment($a, comment));
    }

    /**
     * Hijacks an existing {@code Generated} annotation of a given target. If no such annotation exists, the annotation will be
     * {@linkplain de.informaticum.xjc.util.CodeRetrofit#copyAnnotation(com.sun.codemodel.JAnnotationUse, JAnnotatable) copied} from the given template component. If there is no
     * such template annotation, a new empty annotation will be attached.
     * 
     * @implNote This method sets the {@code date} field if there is no current date value and unless {@link #optionAdoptGeneratedNoDate date is suppressed}.
     * @param $template
     *            the template component to copy the {@code Generated} annotation from (if necessary and if present)
     * @param $target
     *            the target of the {@code Generated} annotation
     * @param driver
     *            the XJC code generator class to be named as the origin of the {@code Generated} annotation
     * @param comment
     *            the comment to put into the {@code Generated} annotation
     * @return the annotation instance for further actions; the {@linkplain Optional#empty() empty Optional} if {@link #optionAdoptGenerated} is not activated or if XJC's
     *         own {@code -mark-generated} plug-in {@linkplain #isMarkGeneratedRunningLater() runs later}
     */
    protected final Optional<JAnnotationUse> hijackGeneratedAnnotation(final JAnnotatable $template, final JAnnotatable $target, final Class<?> driver, final String comment) {
        if (this.isMarkGeneratedRunningLater()) {
            return Optional.empty();
        }
        return this.optionAdoptGenerated.getOnActivation(() -> this.getOrCopyOrAttachAnnotation($template, $target, comment))
                              .map($a -> setDriver($a, driver))
                              .map($a -> this.setDateIfMissing($a))
                              .map($a -> setComment($a, comment));
    }

    private final JAnnotationUse getOrCopyOrAttachAnnotation(final JAnnotatable $template, final JAnnotatable $target, final String comment) {
        final var annotationClassName = ofNullable(this.optionAdoptGeneratedClass.getParameterValues().get(0)).orElse(DEFAULT_GENERATED_ANNOTATION);
        final var $annotationClass = this.reference(annotationClassName);
        return $target.annotations().stream()
                                    // either (a) find an existing annotation
                                    .filter($a -> $a.getAnnotationClass().compareTo($annotationClass) == 0).findFirst()
                                    .orElseGet(() -> $template.annotations().stream()
                                                              // or (b) copy an annotation if present
                                                              .filter($a -> $a.getAnnotationClass().compareTo($annotationClass) == 0).findFirst().map($a -> copyAnnotation($a, $target))
                                                              // or (c) create an annotation
                                                              .orElseGet(() -> $target.annotate($annotationClass)));
    }

    private static final JAnnotationUse setDriver(final JAnnotationUse $annotation, final Class<?> driver) {
        return $annotation.param("value", driver.getName());
    }

    private final JAnnotationUse setDateIfMissing(final JAnnotationUse $annotation) {
        return ((!this.optionAdoptGeneratedNoDate.isActivated()) && ($annotation.getAnnotationMembers().get("date") == null)) ? $annotation.param("date", TIMESTAMP) : $annotation;
    }

    private static final JAnnotationUse setComment(final JAnnotationUse $annotation, final String comment) {
        return $annotation.param("comments", comment);
    }

    private static final JAnnotationUse appendComment(final JAnnotationUse $annotation, final String addendum) {
        final var $currentComments = $annotation.getAnnotationMembers().get("comments");
        final var currentCommentsValue = ($currentComments == null) ? "" : render($currentComments);
        if (currentCommentsValue.isBlank()) {
            return $annotation.param("comments", addendum);
        } else {
            return $annotation.param("comments", direct(currentCommentsValue).plus(lit(" " + addendum)));
        }
    }

}

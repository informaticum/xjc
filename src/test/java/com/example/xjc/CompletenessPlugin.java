package com.example.xjc;

import static com.example.xjc.i18n.CompletenessMessages.COMPLETE_COMMENT;
import static com.example.xjc.i18n.CompletenessMessages.COMPLETE_DESCRIPTION;
import static com.example.xjc.i18n.CompletenessMessages.COMPLETE_JAVADOC;
import static com.example.xjc.i18n.CompletenessMessages.OPTION_DESCRIPTION;
import static com.sun.codemodel.JExpr.TRUE;
import static com.sun.codemodel.JMod.PUBLIC;
import static de.informaticum.xjc.util.CodeModelAnalysis.$null;
import static de.informaticum.xjc.util.CodeModelAnalysis.$super;
import static de.informaticum.xjc.util.CodeModelAnalysis.$this;
import static de.informaticum.xjc.util.CodeRetrofit.javadocSection;
import static de.informaticum.xjc.util.OutlineAnalysis.generatedPropertiesOf;
import static de.informaticum.xjc.util.OutlineAnalysis.isRequired;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.List;
import java.util.Map.Entry;
import java.util.OptionalInt;
import java.util.stream.Stream;
import com.sun.codemodel.JExpression;
import com.sun.tools.xjc.outline.ClassOutline;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;
import de.informaticum.xjc.plugins.AdoptAnnotationsPlugin;

public final class CompletenessPlugin
extends AdoptAnnotationsPlugin {

    private static final String IS_COMPLETE = "isComplete";

    private final CommandLineArgument optionMethod = new CommandLineArgument("completeness-method", COMPLETE_DESCRIPTION.text());

    @Override
    public Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>("completeness", OPTION_DESCRIPTION.text());
    }

    @Override
    public List<XjcOption> getPluginArguments() {
        return List.of(this.optionMethod);
    }

    @Override
    protected OptionalInt getExecutionPosition() {
        return OptionalInt.of(350); // between the boilerplate plug-in and the construction plug-in
    }

    @Override
    protected boolean runClass(final ClassOutline clazz) {
        this.optionMethod.doOnActivation(this::generateIsComplete, clazz);
        return true;
    }

    private void generateIsComplete(final ClassOutline clazz) {
        final var $Class = clazz.getImplClass();
        final var $isComplete = $Class.method(PUBLIC, $Class.owner().BOOLEAN, IS_COMPLETE);
        final Stream<JExpression> $inherited = clazz.getSuperClass() == null ? Stream.empty() : Stream.of($super.invoke(IS_COMPLETE));
        final Stream<JExpression> $checks = generatedPropertiesOf(clazz).entrySet().stream()
                                                                        .filter(property -> isRequired(property.getKey()) && !property.getValue().type().isPrimitive())
                                                                        .map(property -> $this.ref(property.getValue()).ne($null));
        $isComplete.body()._return(Stream.concat($inherited, $checks).reduce(JExpression::cand).orElse(TRUE));
        javadocSection($isComplete).append(COMPLETE_JAVADOC.text());
        this.appendGeneratedAnnotation($Class, $isComplete, COMPLETE_COMMENT.format(CompletenessPlugin.class.getName()));
    }

}

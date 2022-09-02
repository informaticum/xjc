package de.informaticum.xjc.ast;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.Modifier.Keyword;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.resolution.types.ResolvedIntersectionType;
import com.github.javaparser.resolution.types.ResolvedType;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;
import com.sun.codemodel.JClassAlreadyExistsException;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JIntersectionType;
import com.sun.codemodel.JMod;

/**
 * Tests mappings of {@link AST2CodeModelUtil} that are not reached by the test sources: all modifiers, and resolved intersection types.
 */
public class AST2CodeModelUtilTest {

    @Test
    public void testModifierMapping() {
        final Map<Keyword, Integer> expected = Map.ofEntries(Map.entry(Keyword.ABSTRACT, JMod.ABSTRACT), Map.entry(Keyword.FINAL, JMod.FINAL),
                                                             Map.entry(Keyword.NATIVE, JMod.NATIVE), Map.entry(Keyword.PRIVATE, JMod.PRIVATE),
                                                             Map.entry(Keyword.PROTECTED, JMod.PROTECTED), Map.entry(Keyword.PUBLIC, JMod.PUBLIC),
                                                             Map.entry(Keyword.STATIC, JMod.STATIC), Map.entry(Keyword.SYNCHRONIZED, JMod.SYNCHRONIZED),
                                                             Map.entry(Keyword.TRANSIENT, JMod.TRANSIENT), Map.entry(Keyword.VOLATILE, JMod.VOLATILE));
        for (final var keyword : Keyword.values()) {
            // all other keywords (default, strictfp, transitive, sealed, non-sealed, ...) are deliberately ignored
            assertThat(AST2CodeModelUtil.correspondingModifier(new Modifier(keyword))).as("mapping of %s", keyword).isEqualTo(expected.getOrDefault(keyword, JMod.NONE));
        }
    }

    @Test
    public void testResolvedIntersectionType()
    throws JClassAlreadyExistsException {
        final var parser = new JavaParser(new ParserConfiguration().setSymbolResolver(new JavaSymbolSolver(new ReflectionTypeSolver())));
        final var cu = parser.parse("class Holder { Runnable r; CharSequence c; }").getResult().orElseThrow();
        final List<ResolvedType> bounds = List.of(cu.findAll(FieldDeclaration.class).get(0).getElementType().resolve(),
                                                  cu.findAll(FieldDeclaration.class).get(1).getElementType().resolve());
        final var model = new JCodeModel();
        final var $Scope = model._class("my.Scope");
        final var $type = AST2CodeModelUtil.correspondingType($Scope, new ResolvedIntersectionType(bounds));
        assertThat($type).isInstanceOf(JIntersectionType.class);
        assertThat($type.fullName()).isEqualTo("java.lang.Runnable & java.lang.CharSequence");
    }

}

package de.informaticum.xjc.api;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.stream.Stream;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

/**
 * Tests that each resource bundle contains exactly one entry for each constant of the according enum, and no further entries, and that each entry has a proper text. The enums
 * are found by ArchUnit, so none of them can be forgotten.
 */
@RunWith(Parameterized.class)
public class ResourceBundleCompletenessTest {

    @Parameters(name = "{0}")
    public static Iterable<Class<?>> enums() {
        final var mainClasses = new ClassFileImporter().withImportOption(new DoNotIncludeTests()).importPackages("de.informaticum.xjc");
        final var enums = mainClasses.stream().filter(JavaClass::isEnum).filter(c -> c.isAssignableTo(ResourceBundleEntry.class)).map(JavaClass::reflect).collect(toList());
        // without any parameter, no test would be run at all
        assertThat(enums).isNotEmpty();
        return enums;
    }

    @Parameter(0)
    public Class<? extends ResourceBundleEntry> messages;

    @Test
    public void testOneToOneMappingOfResourceBundleKeysAndEnumConstants() {
        final var constants = this.messages.getEnumConstants();
        assertThat(constants[0].bundle().keySet()).containsExactlyInAnyOrderElementsOf(Stream.of(constants).map(ResourceBundleEntry::name).collect(toList()));
    }

    @Test
    public void testTextOfEachKey() {
        assertThat(this.messages.getEnumConstants()).allSatisfy(key -> assertThat(key.text()).isNotEmpty().isEqualTo(key.format()).doesNotContain("the the"));
    }

}

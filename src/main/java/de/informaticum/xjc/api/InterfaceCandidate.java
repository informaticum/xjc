package de.informaticum.xjc.api;

import static de.informaticum.xjc.util.ClassLoadingUtil.loadClass;
import static java.lang.String.format;
import javax.lang.model.SourceVersion;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JDefinedClass;
import de.informaticum.xjc.impl.ClassBasedInterfaceCandidate;
import de.informaticum.xjc.impl.JDefinedClassBasedInterfaceCandidate;
import de.informaticum.xjc.impl.NoopInterfaceCandidate;
import de.informaticum.xjc.util.CodeModelAnalysis;

/**
 * This interface candidate {@linkplain #name() refers to an interface} (either existing or generated/planned) and provides two main features:
 * <ol>
 * <li>{@linkplain #isCompliedBy(JDefinedClass) a method to check} whether or not a generated class is identified to be compliant with the referred interface,</li>
 * <li>{@linkplain #addInterfaceInto(JDefinedClass) a method to add} the referred interface into a given generated class.</li>
 * </ol>
 *
 * @see #of(JDefinedClass)
 * @see #of(Class)
 * @see #of(String)
 */
public abstract interface InterfaceCandidate {

    /**
     * Returns the name of this interface candidate.
     *
     * @return the (fully-qualified) name of the interface (either existing or planned) referred by this interface candidate
     */
    public abstract String name();

    /**
     * Checks whether or not a given generated class is identified to be compliant with {@linkplain #name() the referred interface}. Examples are:
     * <ul>
     * <li>all methods of {@linkplain #name() the referred interface} (and its super interfaces) are technically overridden by the given generated class,</li>
     * <li>a given generated class is identified to comply a marker interface (for whatever reason),</li>
     * <li>... any other arbitrary reason. (So, obviously, it's up to you whether the resulting code can be compiled or not.)</li>
     * </ul>
     *
     * @param $Class
     *            the generated class to analyse
     * @return {@code true} iff the given generated class is identified to be compliant with the referred interface
     */
    public abstract boolean isCompliedBy(final JDefinedClass $Class);

    /**
     * Add {@linkplain #name() the referred interface} into the given generated class' {@linkplain JDefinedClass#_implements() list of implemented interfaces}.
     *
     * @param $Target
     *            the generated class to add the referred interface
     */
    public abstract void addInterfaceInto(final JDefinedClass $Target);

    /**
     * Checks whether {@linkplain #name() the referred interface} is known within the scope of the given code model, i.e., whether this interface candidate has any knowledge
     * about the interface API. An unknown interface candidate is never {@linkplain #isCompliedBy(JDefinedClass) complied} with, so it is never
     * {@linkplain #addInterfaceInto(JDefinedClass) added} to any class.
     *
     * @param $model
     *            the code model to use for lookup
     * @return {@code true} iff the referred interface is known within the scope of the given code model
     * @implSpec This default implementation returns {@code true}.
     */
    public default boolean isKnownIn(final JCodeModel $model) {
        return true;
    }

    /**
     * Creates an instance of {@link InterfaceCandidate} based on the given generated class. (Note, that class must represent an interface!)
     *
     * @param $Candidate
     *            the given generated class
     * @return the according instance of {@link InterfaceCandidate}
     * @throws IllegalArgumentException
     *             if the given generated class does not represent an interface
     * @see JDefinedClassBasedInterfaceCandidate
     */
    public static InterfaceCandidate of(final JDefinedClass $Candidate)
    throws IllegalArgumentException {
        return new JDefinedClassBasedInterfaceCandidate($Candidate);
    }

    /**
     * Creates an instance of {@link InterfaceCandidate} based on the given class. (Note, that class must represent an interface!)
     *
     * @param candidate
     *            the given class
     * @return the according instance of {@link InterfaceCandidate}
     * @throws IllegalArgumentException
     *             if the given class does not represent an interface
     * @see ClassBasedInterfaceCandidate
     */
    public static InterfaceCandidate of(final Class<?> candidate)
    throws IllegalArgumentException {
        return new ClassBasedInterfaceCandidate(candidate);
    }

    /**
     * Creates an instance of {@link InterfaceCandidate} based on the given class name. (Note, that class must represent an interface!)
     *
     * @implNote A runtime class is {@linkplain de.informaticum.xjc.util.ClassLoadingUtil#loadClass(String) loaded} the very same way as the super classes of the generated
     *           classes are loaded on the compliance check.
     * @param candidate
     *            the given class name
     * @return the according instance of {@link InterfaceCandidate}
     * @throws IllegalArgumentException
     *             if the given class name does not represent an interface
     */
    public static InterfaceCandidate of(final String candidate)
    throws IllegalArgumentException {
        if (candidate == null) {
            throw new IllegalArgumentException(format("The given FQCN [%s] must be not null!", candidate));
        }
        if (candidate.isBlank()) {
            throw new IllegalArgumentException(format("The given FQCN [%s] must be not blank!", candidate));
        }
        if (!SourceVersion.isName(candidate)) {
            throw new IllegalArgumentException(format("The given FQCN [%s] must be a syntactically valid qualified name in Java!", candidate));
        }
        final var loaded = loadClass(candidate);
        if (loaded.isPresent()) {
            // Case 1/3: JRE class
            return InterfaceCandidate.of(loaded.get());
        } else {
            return new InterfaceCandidate() {
                @Override
                public final String name() {
                    return candidate;
                }
                private final InterfaceCandidate resolve(final JCodeModel $scope) {
                    final var $lookup = CodeModelAnalysis.getClass($scope, candidate);
                    if ($lookup instanceof JDefinedClass) {
                        // Case 2/3: JDefinedClass
                        return InterfaceCandidate.of((JDefinedClass) $lookup);
                    } else {
                        // Case 3/3: Anything else
                        return new NoopInterfaceCandidate(candidate);
                    }
                }
                @Override
                public final boolean isCompliedBy(final JDefinedClass $Class) {
                    return this.resolve($Class.owner()).isCompliedBy($Class);
                }
                @Override
                public final boolean isKnownIn(final JCodeModel $model) {
                    return this.resolve($model).isKnownIn($model);
                }
                @Override
                public final void addInterfaceInto(final JDefinedClass $Target) {
                    this.resolve($Target.owner()).addInterfaceInto($Target);
                }
            };
        }
    }

}

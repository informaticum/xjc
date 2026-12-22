package de.informaticum.xjc.api;

import com.sun.codemodel.JClass;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JType;
import com.sun.tools.xjc.model.Model;
import com.sun.tools.xjc.outline.Outline;
import de.informaticum.xjc.util.CodeModelAnalysis;

/**
 * Convenient actions, based on a given {@link #outline() Outline}.
 */
public abstract interface InitialisedOutline {

    /**
     * Returns the {@link Outline} of the current XJC run.
     *
     * @return the current {@link Outline} instance
     */
    public default Outline outline() {
        throw new IllegalStateException("The current 'Outline' instance has not yet been initialised!");
    }

    /**
     * Returns the model of the current XJC run.
     *
     * @return the {@link Outline#getModel() model} of the current {@link #outline() Outline}
     */
    public default Model model() {
        return this.outline().getModel();
    }

    /**
     * Returns the code model of the current XJC run.
     *
     * @return the {@link Outline#getCodeModel() code model} of the current {@link #outline() Outline}
     */
    public default JCodeModel codeModel() {
        return this.outline().getCodeModel();
    }

    /**
     * This is just a short-cut for {@link JCodeModel#_ref(Class)} (using the current {@linkplain #codeModel() code model}).
     *
     * @implNote This method handles primitive types, array types, and existing {@linkplain Class classes}.
     * @param clazz
     *            the Java class to refer to
     * @return a {@linkplain JType reference} to an existing class from its {@link Class} object
     * @see #_reference(String)
     * @see #reference(Class)
     * @see #reference(String)
     */
    public default JType _reference(final Class<?> clazz) {
        return this.codeModel()._ref(clazz);
    }

    /**
     * Similar to {@link #_reference(Class)}, but instead of {@link Class} this method uses the class name (either binary name or canonical name) to identify the class to refer to.
     * In result, this method supports references to classes created in the current {@linkplain #codeModel() code model} that do not have an according {@link Class} object in the
     * current JVM runtime.
     *
     * @implNote This method handles primitive types, array types, existing {@linkplain Class classes}, and classes defined in the current code model.
     * @param name
     *            the class to refer to (either existing Java class or currently created)
     * @return a {@linkplain JType reference} to a currently created or to an existing class/type from its name
     * @see #_reference(Class)
     * @see #reference(Class)
     * @see #reference(String)
     */
    public default JType _reference(final String name) {
        try {
            // primitive type
            return JType.parse(this.codeModel(), name);
        } catch (final IllegalArgumentException ignoreNonPrimitiveClass) {
            // n-dimensional array (either binary name as specified by {@link Class#getName()} or canonical name as specified by {@link Class#getCanonicalName()})
            if (name.startsWith("[[")) {
                return this._reference(name.substring(1)).array();
            }
            if (name.endsWith("[]")) {
                return this._reference(name.substring(0, name.length() - 2)).array();
            }
            // one-dimensional primitive array (binary name as specified by {@link Class#getName()})
            if ("[Z".equals(name)) {
                return this.codeModel().BOOLEAN.array();
            }
            if ("[B".equals(name)) {
                return this.codeModel().BYTE.array();
            }
            if ("[C".equals(name)) {
                return this.codeModel().CHAR.array();
            }
            if ("[D".equals(name)) {
                return this.codeModel().DOUBLE.array();
            }
            if ("[F".equals(name)) {
                return this.codeModel().FLOAT.array();
            }
            if ("[I".equals(name)) {
                return this.codeModel().INT.array();
            }
            if ("[J".equals(name)) {
                return this.codeModel().LONG.array();
            }
            if ("[S".equals(name)) {
                return this.codeModel().SHORT.array();
            }
            // one-dimensional type array (binary name as specified by {@link Class#getName()})
            if (name.startsWith("[L") && name.endsWith(";")) {
                return this._reference(name.substring(2, name.length() - 1)).array();
            }
            // straight class name
            return CodeModelAnalysis.getClass(this.codeModel(), name);
        }
    }

    /**
     * This is just a short-cut for {@link JCodeModel#ref(Class)} (using the current {@linkplain #codeModel() code model}). In opposite to {@link #_reference(Class)} this method
     * does not support primitive types but returns {@link JClass} instances instead.
     *
     * @implNote This method handles array types, and existing {@linkplain Class classes}.
     * @param clazz
     *            the Java class to refer to
     * @return a {@linkplain JClass reference} to an existing class from its {@link Class} object
     * @see #_reference(String)
     * @see #_reference(Class)
     * @see #reference(String)
     */
    public default JClass reference(final Class<?> clazz) {
        return this.codeModel().ref(clazz);
    }

    /**
     * Similar to {@link #reference(Class)}, but instead of {@link Class} this method uses the class name (either binary name or canonical name) to identify the class to refer to.
     * In result, this method supports references to classes created in the current {@linkplain #codeModel() code model} that do not have an according {@link Class} object in the
     * current JVM runtime. In opposite to {@link #_reference(String)} this method does not support primitive types but returns {@link JClass} instances instead.
     *
     * @implNote This method handles array types, existing {@linkplain Class classes}, and classes defined in the current code model.
     * @param fqcn
     *            the class to refer to (either existing Java class or currently created)
     * @return a {@linkplain JClass reference} to a currently created or to an existing class/type from its name
     * @see #_reference(String)
     * @see #_reference(Class)
     * @see #reference(Class)
     */
    public default JClass reference(final String fqcn) {
        final var $type = this._reference(fqcn);
        if ($type.isPrimitive()) {
            throw new IllegalArgumentException(fqcn + " is a primitive");
        } else {
            return $type.boxify();
        }
    }

}

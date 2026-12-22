package de.informaticum.xjc.plugins;

import java.util.Map.Entry;
import com.sun.codemodel.JDefinedClass;
import com.sun.codemodel.JFieldVar;
import com.sun.codemodel.JMethod;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.FieldOutline;

/**
 * A property of a generated class together with one of its accessor methods, i.e., either its getter method or its setter method.
 */
public final class PropertyAccessor {

    /**
     * The class that declares the property.
     */
    public final ClassOutline clazz;

    /**
     * The field outline of the property.
     */
    public final FieldOutline field;

    /**
     * The implementation class of the {@linkplain #clazz class}.
     */
    public final JDefinedClass $ImplClass;

    /**
     * The generated field variable of the property.
     */
    public final JFieldVar $field;

    /**
     * The accessor method of the property.
     */
    public final JMethod $method;

    /**
     * Creates a new instance of this class.
     *
     * @param accessor
     *            the field outline, mapping to the according field variable and the accessor method (e.g., an entry of
     *            {@link de.informaticum.xjc.util.OutlineAnalysis#generatedGettersOf(ClassOutline)})
     */
    public PropertyAccessor(final Entry<? extends FieldOutline, ? extends Entry<? extends JFieldVar, ? extends JMethod>> accessor) {
        this.clazz = accessor.getKey().parent();
        this.field = accessor.getKey();
        this.$ImplClass = accessor.getKey().parent().getImplClass();
        this.$field = accessor.getValue().getKey();
        this.$method = accessor.getValue().getValue();
        // TODO: Reuse something from com.sun.tools.xjc.outline.FieldAccessor or any of the sub-classes?
    }

}

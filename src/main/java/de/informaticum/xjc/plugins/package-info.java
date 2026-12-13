/**
 * This package contains all ready-to-use informaticum's XJC plug-ins, namely (in the order of their execution, which does not depend on the order of the XJC arguments):
 * <ul>
 * <li>{@link de.informaticum.xjc.plugins.TracePlugin},</li>
 * <li>{@link de.informaticum.xjc.plugins.ReusePlugin},</li>
 * <li>{@link de.informaticum.xjc.plugins.BoilerplatePlugin},</li>
 * <li>{@link de.informaticum.xjc.plugins.ConstructionPlugin},</li>
 * <li>{@link de.informaticum.xjc.plugins.PropertyPlugin}.</li>
 * </ul>
 * {@link de.informaticum.xjc.plugins.AutoInterfacesPlugin} has no fixed position; it runs at the place given by the XJC arguments.
 * Further, it contains the base classes of these plug-ins: {@link de.informaticum.xjc.plugins.AdoptAnnotationsPlugin} adopts the behaviour of XJC's own {@code Generated} plug-in,
 * and {@link de.informaticum.xjc.plugins.AssignmentPlugin} supplies the {@code -general-*} options.
 */
package de.informaticum.xjc.plugins;

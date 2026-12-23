package de.informaticum.xjc.api;

import static de.informaticum.xjc.util.Assertions.assertTrue;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Objects.requireNonNull;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import com.sun.tools.xjc.BadCommandLineException;
import com.sun.tools.xjc.Options;

/**
 * Specific kind of a {@link XjcOption}, intended to be controlled as a command line parameter for custom {@link BasePlugin XJC plug-ins}.
 *
 * @implNote The instances hold their own activation state. Thus, a plug-in must never declare them as static fields: XJC creates new plug-ins for each run, but static fields would
 *           survive and leak the activated options into all subsequent runs within the same JVM.
 */
public final class CommandLineArgument
implements XjcOption {

    /**
     * The prefix for command line options and arguments, i.e. {@value #COMMAND_LINE_OPTION_PREFIX}.
     */
    public static final String COMMAND_LINE_OPTION_PREFIX = "-";

    private final String argument;

    private final String description;

    private final LinkedHashMap<String,String> optionParameters;

    private boolean activated;

    private boolean requested;

    /**
     * Creates a new {@linkplain #isActivated() inactive} instance without any further option arguments.
     *
     * @param argument
     *            the ID/the argument name of this XJC option (must be unique in the execution context)
     * @param description
     *            some short explanation of this XJC option
     */
    public CommandLineArgument(final String argument, final String description) {
        this(argument, description, emptyList());
    }

    /**
     * Creates a new {@linkplain #isActivated() inactive} instance, supporting any number of option arguments.
     *
     * @param argument
     *            the ID/the argument name of this XJC option (must be unique in the execution context)
     * @param description
     *            some short explanation of this XJC option
     * @param optionParameters
     *            the names of all expected option arguments
     */
    public CommandLineArgument(final String argument, final String description, final String... optionParameters) {
        this(argument, description, asList(optionParameters));
    }

    /**
     * Creates a new {@linkplain #isActivated() inactive} instance, expecting a specific number of option arguments.
     *
     * @param argument
     *            the ID/the argument name of this XJC option (must be unique in the execution context)
     * @param description
     *            some short explanation of this XJC option
     * @param optionParameters
     *            the names of all expected option arguments (if any)
     */
    public CommandLineArgument(final String argument, final String description, final List<? extends String> optionParameters) {
        this.argument = requireNonNull(argument).startsWith(COMMAND_LINE_OPTION_PREFIX) ? argument : COMMAND_LINE_OPTION_PREFIX + argument;
        this.description = requireNonNull(description);
        this.optionParameters = new LinkedHashMap<>(optionParameters.size());
        optionParameters.forEach(p -> this.optionParameters.put(p, null));
        this.activated = false;
        this.requested = false;
    }

    @Override
    public final String getArgument() {
        return this.argument;
    }

    @Override
    public final List<String> getParameters() {
        return new ArrayList<>(this.optionParameters.keySet());
    }

    @Override
    public final List<String> getParameterValues() {
        return new ArrayList<>(this.optionParameters.values());
    }

    /**
     * @return short explanation of this XJC option
     */
    @Override
    public final String getDescription() {
        return this.description;
    }

    @Override
    public final boolean isActivated() {
        return this.activated;
    }

    /**
     * Tells whether the user has given this XJC option explicitly. In contrast to {@link #isActivated()}, an option that only has been {@linkplain #activates activated} by another
     * option is not requested: Its result is needed, but it is just an implementation detail of that other option.
     *
     * @return {@code true} iff this XJC option is part of the command line
     */
    public final boolean isRequested() {
        return this.requested;
    }

    @Override
    public final int parseArgument(final Options options, final String[] arguments, int index)
    throws BadCommandLineException {
        final var current = arguments[index];
        assertTrue(this.argument.equals(current), () -> "The option [" + this.argument + "] cannot parse the argument [" + current + "].");
        this.activated = true;
        this.requested = true;
        for (final var entry : this.optionParameters.entrySet()) {
            entry.setValue(options.requireArgument(this.argument, arguments, ++index));
        }
        return 1 + this.optionParameters.size();
    }

    /**
     * Activates the given XJC options, but only if this XJC option {@linkplain #isActivated() is activated itself}.
     *
     * @param affected
     *            further XJC options to be activated if this XJC option {@link #isActivated() is activated itself}
     */
    public final void activates(final CommandLineArgument... affected) {
        this.set(true, affected);
    }

    /**
     * Deactivates the given XJC options, but only if this XJC option {@linkplain #isActivated() is activated itself}.
     *
     * @param affected
     *            further XJC options to be deactivated if this XJC option {@link #isActivated() is activated itself}
     */
    public final void deactivates(final CommandLineArgument... affected) {
        this.set(false, affected);
    }

    private final void set(final boolean state, final CommandLineArgument... affected) {
        if (this.activated) {
            asList(affected).forEach(arg -> arg.activated = state);
        }
    }

    /**
     * @return the ID/the argument name of this XJC option
     */
    @Override
    public final String toString() {
        return this.argument;
    }

}

package de.informaticum.xjc.api;

import static de.informaticum.xjc.api.CommandLineArgument.COMMAND_LINE_OPTION_PREFIX;
import static de.informaticum.xjc.api.i18n.PluginWithXjcOptionsMessages.ADDITIONAL_ARGUMENTS_INTRODUCTION;
import static de.informaticum.xjc.util.Assertions.assertTrue;
import static java.lang.String.format;
import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.joining;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import com.sun.tools.xjc.BadCommandLineException;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.Plugin;

/**
 * Enhanced {@linkplain Plugin XJC plug-in}, providing convenient methods to handle the plug-in's arguments.
 */
public abstract class PluginWithXjcOptions
extends Plugin {

    /**
     * Marker boolean whether or not the command line's arguments have {@linkplain #parseArgument(Options, String[], int) yet been analysed} to activate
     * {@linkplain #getCadgerArguments() the cadger arguments}.
     */
    private final AtomicBoolean cadged = new AtomicBoolean(false);

    /**
     * Creates a new instance of this XJC plug-in.
     */
    protected PluginWithXjcOptions() {
    }

    /**
     * Gets the option name to use for XJC add-on activation; Plus, gets the add-on's description. The strong coupling of both attributes becomes manifest in the usage of the
     * {@link Entry} data structure.
     *
     * @return the name and the description of this XJC add-on
     * @see #getOptionName()
     * @see #getOptionDescription()
     */
    public abstract Entry<String, String> getOptionEntry();

    /**
     * @implNote The current implementation returns the key attribute of {@link #getOptionEntry()}.
     *
     * @see #getOptionEntry()
     * @see #getOptionDescription()
     */
    @Override
    public final String getOptionName() {
        return this.getOptionEntry().getKey();
    }

    /**
     * According to the documentation of {@link #getOptionName()}, this method returns the effective string value to turn on this plug-in. That is, the original option name plus a
     * "{@code -}" prefix.
     * 
     * @return the effective string value to turn on this plug-in
     */
    public final String getCLIOptionName() {
        return COMMAND_LINE_OPTION_PREFIX + this.getOptionName();
    }

    /**
     * Returns the description of this XJC add-on.
     *
     * @implNote The current implementation returns the value attribute of {@link #getOptionEntry()}.
     *
     * @return the description of this XJC add-on
     * @see #getOptionEntry()
     * @see #getOptionName()
     */
    public final String getOptionDescription() {
        return this.getOptionEntry().getValue();
    }

    /**
     * Is there any plug-in argument? Just return all of them here and you will get {@linkplain #parseArgument(Options, String[], int) a default argument parsing} for free.
     *
     * @return all plug-in's command line arguments
     */
    public List<XjcOption> getPluginArguments() {
        return emptyList();
    }

    /**
     * Is there any cadger (a.k.a. stealth-mode) plug-in argument? Just return all of them here and you will get {@linkplain #parseArgument(Options, String[], int) a default
     * argument parsing} for free.
     *
     * @return all plug-in's command line arguments
     */
    public List<XjcOption> getCadgerArguments() {
        return emptyList();
    }

    @Override
    public final String getUsage() {
        final var pluginArgs = this.getPluginArguments();
        final var width = pluginArgs.stream().mapToInt(arg -> arg.getArgument().length()).max().orElse(this.getOptionName().length());
        final var usage = new StringBuilder();
        usage.append(format("  %1$s :  %2$s%n", this.getCLIOptionName(), this.getOptionDescription()));
        pluginArgs.forEach(arg -> {
            final var argNames = arg.getParameters().stream().map(s -> "<" + s + ">").collect(joining(" "));
            usage.append(format("  %1$-" + width + "s :  %2$s%n", arg.getArgument() + (argNames.isBlank() ? "" : " " + argNames), arg.getDescription()));
        });
        if (!this.getCadgerArguments().isEmpty()) {
            usage.append(format("  %s ", ADDITIONAL_ARGUMENTS_INTRODUCTION.text()));
            usage.append(this.getCadgerArguments().stream().map(arg -> {
                final var argNames = arg.getParameters().stream().map(s -> "<" + s + ">").collect(joining(" "));
                return arg.getArgument() + (argNames.isBlank() ? "" : " " + argNames);
            }).collect(joining(", ")));
            usage.append(format("%n"));
        }
        return usage.toString();
    }

    /**
     * @implNote The current implementation parses the arguments and -- if an according argument has been supplied by {@link #getPluginArguments()} -- the
     *           {@linkplain CommandLineArgument#parseArgument(Options, String[], int) specific argument parsing method} will be called.
     * @implNote This plug-in's own {@linkplain #getCLIOptionName() command line option} is consumed as one argument (even though XJC itself already recognises that option,
     *           activates this plug-in, and would count the option as consumed anyway).
     */
    @Override
    public final int parseArgument(final Options options, final String[] arguments, final int index)
    throws BadCommandLineException {
        // First of all, do the cadger arguments parsing
        if (this.cadged.compareAndSet(false, true)) {
            for (var i = 0; i < arguments.length; i++) {
                for (final var cadger : this.getCadgerArguments()) {
                    if (cadger.getArgument().equals(arguments[i])) {
                        final var consumed = cadger.parseArgument(options, arguments, i);
                        assertTrue(consumed > 0, () -> "The option [" + cadger.getArgument() + "] must consume at least one argument, but has consumed: " + consumed);
                        i += (consumed - 1);
                    }
                }
            }
        }
        // Now, consume the current argument if it's either equal to this plug-in's command line option or if it matches any of this plug-in's arguments
        if (this.getCLIOptionName().equals(arguments[index])) {
            return 1;
        } else {
            final var possiblyMatchedArgument = this.getPluginArguments().stream().filter(arg -> arg.getArgument().equals(arguments[index])).findFirst();
            if (possiblyMatchedArgument.isPresent()) {
                this.shareArgument(options, arguments, index);
                return possiblyMatchedArgument.get().parseArgument(options, arguments, index);
            }
            return 0;
        }
    }

    /**
     * Returns those of {@linkplain #getPluginArguments() this plug-in's arguments} that further plug-ins have in common.
     *
     * @return a list of all shared arguments (by default, there is none)
     */
    protected List<XjcOption> getSharedArguments() {
        return emptyList();
    }

    /**
     * Hands over a {@linkplain #getSharedArguments() shared argument} to all other plug-ins that have it in common. (XJC itself hands over each argument only to the first plug-in
     * that consumes it.)
     */
    private final void shareArgument(final Options options, final String[] arguments, final int index)
    throws BadCommandLineException {
        if (this.getSharedArguments().stream().map(XjcOption::getArgument).noneMatch(arguments[index]::equals)) {
            return;
        }
        for (final var plugin : options.getAllPlugins()) {
            if (plugin != this && plugin instanceof PluginWithXjcOptions) {
                for (final var shared : ((PluginWithXjcOptions) plugin).getSharedArguments()) {
                    if (shared.getArgument().equals(arguments[index])) {
                        shared.parseArgument(options, arguments, index);
                    }
                }
            }
        }
    }

}

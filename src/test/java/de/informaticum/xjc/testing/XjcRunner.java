package de.informaticum.xjc.testing;

import static de.informaticum.xjc.util.OutlineAnalysis.fullNameOf;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Arrays.asList;
import static java.util.Collections.unmodifiableList;
import static java.util.Collections.unmodifiableSortedMap;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import com.sun.codemodel.CodeWriter;
import com.sun.codemodel.JCodeModel;
import com.sun.codemodel.JPackage;
import com.sun.tools.xjc.BadCommandLineException;
import com.sun.tools.xjc.ErrorReceiver;
import com.sun.tools.xjc.Language;
import com.sun.tools.xjc.ModelLoader;
import com.sun.tools.xjc.Options;
import com.sun.tools.xjc.Plugin;
import com.sun.tools.xjc.outline.ClassOutline;
import com.sun.tools.xjc.outline.Outline;
import de.informaticum.xjc.api.BasePlugin;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.PluginWithXjcOptions;
import de.informaticum.xjc.api.XjcOption;

/**
 * Test helper that runs XJC in-process against an XML schema (from the test classpath) with arbitrary XJC arguments, including the informaticum's plug-ins (found via
 * {@code META-INF/services}). The result provides the generated sources (in memory), the {@link Outline}, all reported errors/warnings, and the ability to compile the
 * generated code and to load the compiled classes.
 * <p>
 * Usage:
 *
 * <pre>
 * final var result = XjcRunner.forSchema("/xsd/smoke.xsd").args("-p", "smoke", "-informaticum-xjc-boilerplate", "-boilerplate-equals").run();
 * assertThat(result.source("smoke/Person.java")).contains("public boolean equals(");
 * try (final var compiled = result.compile()) {
 *     final var personClass = compiled.loadClass("smoke.Person");
 * }
 * </pre>
 *
 * @implNote The informaticum's plug-ins keep the activation state of their XJC options in static fields. Thus, by default, this runner resets all these options
 *           before each run in order to isolate subsequent runs within the same JVM. Use {@link #keepOptionState()} to observe the original behaviour.
 */
public final class XjcRunner {

    private final List<String> schemaResources;

    private final List<String> arguments = new ArrayList<>();

    private final List<String> lateArguments = new ArrayList<>();

    private boolean resetOptionState = true;

    private XjcRunner(final List<String> schemaResources) {
        this.schemaResources = schemaResources;
    }

    /**
     * @param schemaResource
     *            absolute path of the XML schema within the test classpath, e.g., {@code "/xsd/smoke.xsd"}
     * @return a new runner for the given schema
     */
    public static XjcRunner forSchema(final String schemaResource) {
        return new XjcRunner(List.of(schemaResource));
    }

    /**
     * @param schemaResources
     *            absolute paths of several XML schemas within the test classpath, all processed within one single XJC run
     * @return a new runner for the given schemas
     */
    public static XjcRunner forSchemas(final String... schemaResources) {
        return new XjcRunner(List.of(schemaResources));
    }

    /**
     * @param outline
     *            the outline of an XJC run
     * @param fullName
     *            the fully-qualified name of the requested class
     * @return the according class outline
     * @throws IllegalStateException
     *             if there is no such class outline
     */
    public static ClassOutline classOutline(final Outline outline, final String fullName) {
        return outline.getClasses().stream().filter(c -> fullNameOf(c).equals(fullName)).findFirst()
                      .orElseThrow(() -> new IllegalStateException("No such generated class: " + fullName));
    }

    /**
     * @param xjcArguments
     *            further XJC arguments (e.g., {@code "-p", "my.pakkage"} or plug-in options)
     * @return this runner
     */
    public XjcRunner args(final String... xjcArguments) {
        this.arguments.addAll(asList(xjcArguments));
        return this;
    }

    /**
     * Arguments to be parsed one by one after all other arguments have been parsed, just like Apache CXF does with {@code -mark-generated} if its option
     * {@code markGenerated} is set (i.e., {@code opts.parseArgument(new String[] { "-mark-generated" }, 0)} after {@code opts.parseArguments(xjcArgs)}).
     *
     * @param xjcArguments
     *            the XJC arguments to be parsed late, each on its own
     * @return this runner
     */
    public XjcRunner lateArgs(final String... xjcArguments) {
        this.lateArguments.addAll(asList(xjcArguments));
        return this;
    }

    /**
     * Do not reset the (static) activation state of the plug-ins' XJC options before running. Intended only for tests documenting that the activation state leaks into subsequent
     * runs.
     *
     * @return this runner
     */
    public XjcRunner keepOptionState() {
        this.resetOptionState = false;
        return this;
    }

    /**
     * Runs XJC: parses the arguments, loads the model, generates the code (incl. running all activated plug-ins), and renders all sources in memory.
     *
     * @return the result of this XJC run
     */
    public XjcResult run() {
        return generate(this.parse());
    }

    /**
     * Only parses the arguments, i.e., the first part of {@link #run()}. Thus, several XJC runs may be interleaved.
     *
     * @return the options to be used by {@link #generate(Options)}
     */
    public Options parse() {
        final var options = new Options();
        options.setSchemaLanguage(Language.XMLSCHEMA);
        options.noFileHeader = true;
        for (final var schemaResource : this.schemaResources) {
            final var schema = XjcRunner.class.getResource(schemaResource);
            if (schema == null) {
                throw new IllegalArgumentException("Schema not found in test classpath: " + schemaResource);
            }
            options.addGrammar(new InputSource(schema.toExternalForm()));
        }
        if (this.resetOptionState) {
            resetOptionState(options.getAllPlugins());
        }
        try {
            options.parseArguments(this.arguments.toArray(String[]::new));
            for (final var lateArgument : this.lateArguments) {
                if (options.parseArgument(new String[] { lateArgument }, 0) == 0) {
                    throw new BadCommandLineException("unrecognized parameter " + lateArgument);
                }
            }
        } catch (final BadCommandLineException bad) {
            throw new IllegalArgumentException("Invalid XJC arguments " + this.arguments + " " + this.lateArguments + ": " + bad.getMessage(), bad);
        }
        return options;
    }

    /**
     * Loads the model, generates the code (incl. running all activated plug-ins), and renders all sources in memory, i.e., the second part of {@link #run()}.
     *
     * @param options
     *            the options as returned by {@link #parse()}
     * @return the result of this XJC run
     */
    public static XjcResult generate(final Options options) {
        final var receiver = new CollectingErrorReceiver();
        final var codeModel = new JCodeModel();
        final var model = ModelLoader.load(options, codeModel, receiver);
        final var outline = model == null ? null : model.generateCode(options, receiver);
        final var sources = outline == null ? new TreeMap<String, String>() : render(codeModel);
        return new XjcResult(options, codeModel, outline, sources, receiver.errors, receiver.warnings);
    }

    private static SortedMap<String, String> render(final JCodeModel codeModel) {
        final var sources = new TreeMap<String, String>();
        final var writer = new InMemoryCodeWriter(sources);
        try {
            codeModel.build(writer, writer);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        return sources;
    }

    /**
     * Resets the activation state (and the parameter values) of all XJC options of all informaticum's plug-ins.
     *
     * @param plugins
     *            the plug-ins to reset
     */
    private static void resetOptionState(final List<? extends Plugin> plugins) {
        for (final var plugin : plugins) {
            if (plugin instanceof PluginWithXjcOptions) {
                final var informaticum = (PluginWithXjcOptions) plugin;
                Stream.concat(informaticum.getPluginArguments().stream(), informaticum.getCadgerArguments().stream()).forEach(XjcRunner::reset);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void reset(final XjcOption option) {
        if (option instanceof CommandLineArgument) {
            try {
                final var activated = CommandLineArgument.class.getDeclaredField("activated");
                activated.setAccessible(true);
                activated.setBoolean(option, false);
                final var parameters = CommandLineArgument.class.getDeclaredField("optionParameters");
                parameters.setAccessible(true);
                ((LinkedHashMap<String, String>) parameters.get(option)).replaceAll((name, value) -> null);
            } catch (final ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot reset XJC option " + option, e);
            }
        }
    }

    /**
     * The result of a single XJC run.
     */
    public static final class XjcResult {

        private final Options options;

        private final JCodeModel codeModel;

        private final Outline outline;

        private final SortedMap<String, String> sources;

        private final List<SAXParseException> errors;

        private final List<SAXParseException> warnings;

        private XjcResult(final Options options, final JCodeModel codeModel, final Outline outline, final SortedMap<String, String> sources, final List<SAXParseException> errors,
                          final List<SAXParseException> warnings) {
            this.options = options;
            this.codeModel = codeModel;
            this.outline = outline;
            this.sources = unmodifiableSortedMap(sources);
            this.errors = unmodifiableList(errors);
            this.warnings = unmodifiableList(warnings);
        }

        /**
         * Runs all active informaticum's plug-ins a second time on the already generated (and already modified) code. This simulates a situation where the code the
         * plug-ins intend to generate already exists (e.g., by another plug-in or by a binding customisation).
         *
         * @return the result of the second run (sharing the options, the code model, and the outline with this result)
         */
        public XjcResult rerunInformaticumPlugins() {
            if (this.outline == null) {
                throw new IllegalStateException("XJC run was not successful");
            }
            final var receiver = new CollectingErrorReceiver();
            for (final var plugin : this.options.activePlugins) {
                if (plugin instanceof BasePlugin) {
                    try {
                        plugin.run(this.outline, this.options, receiver);
                    } catch (final SAXException e) {
                        // already reported to the receiver
                    }
                }
            }
            return new XjcResult(this.options, this.codeModel, this.outline, render(this.codeModel), receiver.errors, receiver.warnings);
        }

        /**
         * @return the XJC options of this run (incl. the active plug-ins)
         */
        public Options options() {
            return this.options;
        }

        /**
         * @return the code model of this run
         */
        public JCodeModel codeModel() {
            return this.codeModel;
        }

        /**
         * @return the outline of this run, or {@code null} if the model could not be loaded or the code generation failed (see {@link #errors()})
         */
        public Outline outline() {
            return this.outline;
        }

        /**
         * @return all generated files, keyed by their relative path (e.g., {@code "smoke/Person.java"}), sorted by path
         */
        public SortedMap<String, String> sources() {
            return this.sources;
        }

        /**
         * @param relativePath
         *            the relative path of a generated file, e.g., {@code "smoke/Person.java"}
         * @return the content of that generated file
         * @throws IllegalArgumentException
         *             if no such file has been generated
         */
        public String source(final String relativePath) {
            final var source = this.sources.get(relativePath);
            if (source == null) {
                throw new IllegalArgumentException("No such generated file: " + relativePath + "; generated files are: " + this.sources.keySet());
            }
            return source;
        }

        /**
         * @param relativePath
         *            the relative path of a generated file, e.g., {@code "smoke/Person.java"}
         * @param declaration
         *            the beginning of a member's declaration, e.g., {@code "public String getName("}
         * @return the source of the first member of that generated file with the given declaration, from its declaration up to (and including) its closing brace
         * @throws IllegalArgumentException
         *             if no such file has been generated or if that file does not contain the given declaration
         */
        public String member(final String relativePath, final String declaration) {
            final var source = this.source(relativePath);
            final var begin = source.indexOf(declaration);
            if (begin < 0) {
                throw new IllegalArgumentException("No such declaration in " + relativePath + ": " + declaration);
            }
            var depth = 0;
            for (var i = source.indexOf('{', begin); i < source.length(); i++) {
                if (source.charAt(i) == '{') {
                    depth++;
                } else if (source.charAt(i) == '}' && --depth == 0) {
                    return source.substring(begin, i + 1);
                }
            }
            throw new IllegalArgumentException("Incomplete declaration in " + relativePath + ": " + declaration);
        }

        /**
         * @return all errors (incl. fatal errors) reported during this run
         */
        public List<SAXParseException> errors() {
            return this.errors;
        }

        /**
         * @return all warnings reported during this run
         */
        public List<SAXParseException> warnings() {
            return this.warnings;
        }

        /**
         * @return {@code true} if the code generation succeeded without any error
         */
        public boolean isSuccessful() {
            return this.outline != null && this.errors.isEmpty();
        }

        /**
         * Writes all generated files into the given directory.
         *
         * @param directory
         *            the target directory
         * @throws UncheckedIOException
         *             if writing fails
         */
        public void writeTo(final Path directory) {
            this.sources.forEach((path, content) -> {
                try {
                    final var file = directory.resolve(path);
                    Files.createDirectories(file.getParent());
                    Files.writeString(file, content, UTF_8);
                } catch (final IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        }

        /**
         * Compiles all generated Java sources (using the current test classpath) and returns a class loader for the compiled classes. The Javadoc is checked,
         * too (see {@link #compile(Map)}).
         *
         * @return the compiled classes; to be closed after usage (removes the temporary directories)
         * @throws AssertionError
         *             if the generated code does not compile or its Javadoc is flawed (listing all compiler diagnostics, each prefixed by its locale-independent diagnostic code
         *             in brackets, e.g., {@code [compiler.err.doesnt.exist]})
         */
        public CompiledClasses compile() {
            return this.compile(Map.of());
        }

        /**
         * Compiles all generated Java sources together with the given additional sources (e.g., a user-written implementation class the generated code refers to; using the
         * current test classpath) and returns a class loader for the compiled classes.
         * <p>
         * The Javadoc (incl. the one of private members) is checked by {@code doclint}, e.g., for broken links and invalid HTML. Its group {@code missing} is excluded, because
         * XJC itself generates many members (e.g., all fields) without or with incomplete Javadoc. Any warning is an error, except for the ones on API marked for removal,
         * which XJC still uses.
         *
         * @param additionalSources
         *            additional Java sources, keyed by their relative path (e.g., {@code "smoke/MyPerson.java"})
         * @return the compiled classes; to be closed after usage (removes the temporary directories)
         * @throws AssertionError
         *             if the code does not compile or its Javadoc is flawed (listing all compiler diagnostics, each prefixed by its locale-independent diagnostic code in
         *             brackets, e.g., {@code [compiler.err.doesnt.exist]})
         */
        public CompiledClasses compile(final Map<String, String> additionalSources) {
            try {
                final var sourceDir = Files.createTempDirectory("xjc-runner-sources");
                final var classDir = Files.createTempDirectory("xjc-runner-classes");
                this.writeTo(sourceDir);
                for (final var additional : additionalSources.entrySet()) {
                    final var path = sourceDir.resolve(additional.getKey());
                    Files.createDirectories(path.getParent());
                    Files.writeString(path, additional.getValue(), UTF_8);
                }
                final var javaFiles = Stream.concat(this.sources.keySet().stream(), additionalSources.keySet().stream()).filter(p -> p.endsWith(".java")).map(sourceDir::resolve)
                                            .map(Path::toFile).collect(toList());
                final var compiler = ToolProvider.getSystemJavaCompiler();
                final var diagnostics = new DiagnosticCollector<JavaFileObject>();
                try (final var fileManager = compiler.getStandardFileManager(diagnostics, null, UTF_8)) {
                    final var compilerOptions = asList("-d", classDir.toString(), "-classpath", System.getProperty("java.class.path"), "-proc:none", "-encoding", "UTF-8",
                                                       "-Xmaxerrs", "100000", "-Xmaxwarns", "100000", "-Xlint:-removal", "-Xdoclint:all/private,-missing", "-Werror");
                    final var task = compiler.getTask(null, fileManager, diagnostics, compilerOptions, null, fileManager.getJavaFileObjectsFromFiles(javaFiles));
                    if (!task.call()) {
                        // render the diagnostics before deleting the sources, because javac reads the source line to render it ("(source unavailable)" otherwise)
                        final var message = "Generated code does not compile:\n" + diagnostics.getDiagnostics().stream().map(d -> "[" + codeOf(d) + "] " + d).collect(joining("\n"));
                        deleteRecursively(sourceDir);
                        deleteRecursively(classDir);
                        throw new AssertionError(message);
                    }
                }
                deleteRecursively(sourceDir);
                return new CompiledClasses(classDir);
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /**
         * The diagnostic code, independent of the JDK: {@code javac} 11 and 17 name the assignment of a final variable differently than {@code javac} 21 and 25.
         */
        private static String codeOf(final Diagnostic<?> diagnostic) {
            return diagnostic.getCode().replace("cant.assign.val.to.final.var", "cant.assign.val.to.var");
        }

    }

    /**
     * The compiled classes of an XJC run, loadable by a dedicated class loader.
     */
    public static final class CompiledClasses
    implements AutoCloseable {

        private final Path classDir;

        private final URLClassLoader classLoader;

        private CompiledClasses(final Path classDir)
        throws IOException {
            this.classDir = classDir;
            this.classLoader = new URLClassLoader(new URL[] { classDir.toUri().toURL() }, XjcRunner.class.getClassLoader());
        }

        /**
         * @param className
         *            the fully-qualified name of a generated class
         * @return the compiled class
         * @throws ClassNotFoundException
         *             if no such class has been generated
         */
        public Class<?> loadClass(final String className)
        throws ClassNotFoundException {
            return this.classLoader.loadClass(className);
        }

        @Override
        public void close()
        throws IOException {
            this.classLoader.close();
            deleteRecursively(this.classDir);
        }

    }

    private static void deleteRecursively(final Path directory)
    throws IOException {
        try (final var paths = Files.walk(directory)) {
            for (final var path : paths.sorted(Comparator.reverseOrder()).collect(toList())) {
                Files.deleteIfExists(path);
            }
        }
    }

    private static final class CollectingErrorReceiver
    extends ErrorReceiver {

        private final List<SAXParseException> errors = new ArrayList<>();

        private final List<SAXParseException> warnings = new ArrayList<>();

        @Override
        public void error(final SAXParseException exception) {
            this.errors.add(exception);
        }

        @Override
        public void fatalError(final SAXParseException exception) {
            this.errors.add(exception);
        }

        @Override
        public void warning(final SAXParseException exception) {
            this.warnings.add(exception);
        }

        @Override
        public void info(final SAXParseException exception) {
            // ignore
        }

    }

    private static final class InMemoryCodeWriter
    extends CodeWriter {

        private final SortedMap<String, String> sources;

        private InMemoryCodeWriter(final SortedMap<String, String> sources) {
            this.sources = sources;
        }

        @Override
        public OutputStream openBinary(final JPackage pakkage, final String fileName) {
            final var path = (pakkage.isUnnamed() ? "" : pakkage.name().replace('.', '/') + "/") + fileName;
            return new ByteArrayOutputStream() {
                @Override
                public void close()
                throws IOException {
                    super.close();
                    InMemoryCodeWriter.this.sources.put(path, this.toString(UTF_8));
                }
            };
        }

        @Override
        public void close() {
            // nothing to do
        }

    }

}

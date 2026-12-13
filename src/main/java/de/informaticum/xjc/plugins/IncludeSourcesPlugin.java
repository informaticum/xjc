package de.informaticum.xjc.plugins;

import static de.informaticum.xjc.ast.AstWorker.ALL_AVAILABLE_RUNTIME_CLASSES;
import static de.informaticum.xjc.plugins.i18n.IncludeSourcesPluginMessages.OPTION_DESCRIPTION;
import static de.informaticum.xjc.plugins.i18n.IncludeSourcesPluginMessages.SOURCES_ROOT_FOLDER_DESCRIPTION;
import static de.informaticum.xjc.util.Assertions.fail;
import static java.lang.String.format;
import static java.nio.file.Files.walkFileTree;
import static java.util.Arrays.asList;
import static org.slf4j.LoggerFactory.getLogger;
import java.io.IOException;
import java.nio.file.Path;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.List;
import java.util.Map.Entry;
import de.informaticum.xjc.api.BasePlugin;
import de.informaticum.xjc.api.CommandLineArgument;
import de.informaticum.xjc.api.XjcOption;
import de.informaticum.xjc.ast.AST2CodeModelSkeleton;
import de.informaticum.xjc.ast.AST2CodeModelStub;
import de.informaticum.xjc.ast.AST2CodeModelUnmarker;
import de.informaticum.xjc.ast.AstWorker;
import org.slf4j.Logger;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/**
 * Specific {@linkplain com.sun.tools.xjc.Plugin XJC plug-in} to include further Java sources, i.e., to provide their types within the code model.
 */
public final class IncludeSourcesPlugin
extends BasePlugin {

    private static final Logger LOG = getLogger(IncludeSourcesPlugin.class);
    private static final String RUN_PARSING = "Run source code parsing for files within directory [{}].";
    private static final String SKIP_PARSING = "Skip source code parsing of path [{}] because {}.";
    private static final String BECAUSE_PATH_IS_NOT_EXISTING = "this path does not exist";
    private static final String BECAUSE_PATH_IS_NOT_A_DIRECTORY = "this path is not a directory";
    private static final String BECAUSE_PATH_IS_NOT_READABLE = "this directory cannot be read";
    private static final String CREATE_AST2CM_SKELETONS = "Define a skeletal code-model class for each parsed type.";
    private static final String CREATE_AST2CM_STUBS = "Amend stub components into each skeletal code-model class.";
    private static final String UNMARK_AST2CM_STUBS = "Unmark each skeletal code-model class.";
    private static final String UNPARSABLE_SOURCE = "Java source file [%s] cannot be parsed and is ignored: %s";

    private static final String OPTION_NAME = "informaticum-xjc-sources";
    private final CommandLineArgument optionSourcesRootFolder = new CommandLineArgument("sources-folder", SOURCES_ROOT_FOLDER_DESCRIPTION.format("path"), "path");

    /**
     * Creates a new instance of this XJC plug-in.
     */
    public IncludeSourcesPlugin() {
    }

    @Override
    public final Entry<String, String> getOptionEntry() {
        return new SimpleImmutableEntry<>(OPTION_NAME, OPTION_DESCRIPTION.text());
    }

    @Override
    public final List<XjcOption> getPluginArguments() {
        return asList(this.optionSourcesRootFolder);
    }

    @Override
    protected final boolean prepareRun()
    throws IOException, SAXException {
        if (this.optionSourcesRootFolder.isActivated()) {
            final var sourcesDirectory = Path.of(this.optionSourcesRootFolder.getParameterValues().get(0));
            if (!sourcesDirectory.toFile().exists()) {
                LOG.error(SKIP_PARSING, sourcesDirectory, BECAUSE_PATH_IS_NOT_EXISTING);
                fail(() -> "The path [" + sourcesDirectory.toAbsolutePath() + "] must exist.");
            } else if (!sourcesDirectory.toFile().isDirectory()) {
                LOG.error(SKIP_PARSING, sourcesDirectory, BECAUSE_PATH_IS_NOT_A_DIRECTORY);
                fail(() -> "The path [" + sourcesDirectory.toAbsolutePath() + "] must be a directory.");
            } else if (!sourcesDirectory.toFile().canRead()) {
                LOG.error(SKIP_PARSING, sourcesDirectory, BECAUSE_PATH_IS_NOT_READABLE);
                fail(() -> "The path [" + sourcesDirectory.toAbsolutePath() + "] must be readable.");
            } else {
                LOG.info(RUN_PARSING, sourcesDirectory);
                this.createSkeletons(sourcesDirectory);
                this.createStubs(sourcesDirectory);
                this.unmarkSkeletons(sourcesDirectory);
            }
        }
        return true;
    }

    private final void createSkeletons(final Path sourcesDirectory)
    throws IOException, SAXException {
        LOG.debug(CREATE_AST2CM_SKELETONS);
        final var ast2skeleton = new AST2CodeModelSkeleton();
        final var skeletonWorker = new AstWorker(cu -> ast2skeleton.visit(cu, this.codeModel().rootPackage()));
        walkFileTree(sourcesDirectory, skeletonWorker);
        // report each unparsable source file once (all further passes skip the same files)
        for (final var failure : skeletonWorker.getFailures().entrySet()) {
            final var file = failure.getKey();
            this.errorHandler().warning(new SAXParseException(format(UNPARSABLE_SOURCE, file, failure.getValue()), null, file.toUri().toString(), -1, -1));
        }
    }

    private final void createStubs(final Path sourcesDirectory)
    throws IOException {
        LOG.debug(CREATE_AST2CM_STUBS);
        final var ast2stub = new AST2CodeModelStub();
        final var stubWorker = new AstWorker(sourcesDirectory, ALL_AVAILABLE_RUNTIME_CLASSES, cu -> ast2stub.visit(cu, this.codeModel().rootPackage()));
        walkFileTree(sourcesDirectory, stubWorker);
    }

    private final void unmarkSkeletons(final Path sourcesDirectory)
    throws IOException {
        LOG.debug(UNMARK_AST2CM_STUBS);
        final var ast2unmarker = new AST2CodeModelUnmarker();
        final var unmarkerWorker = new AstWorker(cu -> ast2unmarker.visit(cu, this.codeModel().rootPackage()));
        walkFileTree(sourcesDirectory, unmarkerWorker);
    }

}

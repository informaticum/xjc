package de.informaticum.xjc.util;

import static de.informaticum.xjc.util.i18n.LenienceMessages.SERIOUS_PROBLEM;
import static java.lang.Boolean.parseBoolean;
import static java.util.Optional.ofNullable;

/**
 * Util class (technically a non-instantiable enum container) to provide the lenience mode, which allows to skip the assertions on unexpected situations.
 */
public enum Lenience {
    ;

    private static final String LENIENCE_PROPERTY = "informaticum.xjc.lenience";

    /**
     * Marker boolean whether or not the lenience mode has been enabled by the system property {@value #LENIENCE_PROPERTY}. If enabled, unexpected situations do not break the XJC
     * run.
     */
    public static final boolean LENIENT = parseBoolean(ofNullable(System.getProperty(LENIENCE_PROPERTY)).orElse("").strip());

    /**
     * The failure message to be used if an unexpected situation breaks the XJC run, i.e., if the lenience mode is not {@linkplain #LENIENT enabled}.
     */
    public static final String LENIENT_BREAKPOINT_MESSAGE = SERIOUS_PROBLEM.format(LENIENCE_PROPERTY);

}
